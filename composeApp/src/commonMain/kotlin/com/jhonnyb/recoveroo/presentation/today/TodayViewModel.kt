package com.jhonnyb.recoveroo.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class TodayViewModel(
    private val routineRepository: RoutineRepository,
    private val sessionLogRepository: SessionLogRepository,
    private val currentTimeMillisProvider: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) : ViewModel() {

    private val mutableState = MutableStateFlow(TodayState())
    val state: StateFlow<TodayState> = mutableState.asStateFlow()

    private val effectChannel = Channel<TodayEffect>(capacity = Channel.BUFFERED)
    val effects: Flow<TodayEffect> = effectChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                routineRepository.getActiveRoutines(),
                sessionLogRepository.getRecentSessions(limit = RECENT_SESSIONS_LIMIT),
            ) { activeRoutines, recentSessions ->
                buildTodayState(activeRoutines = activeRoutines, recentSessions = recentSessions)
            }.collect { nextState ->
                mutableState.update { nextState }
            }
        }
    }

    fun onIntent(intent: TodayIntent) {
        when (intent) {
            is TodayIntent.StartSession -> {
                val targetRoutine = mutableState.value.routines.firstOrNull {
                    it.identifier == intent.routineId
                }
                if (targetRoutine != null && targetRoutine.canStartSession) {
                    effectChannel.trySend(
                        TodayEffect.NavigateToGuidedSession(routineId = intent.routineId),
                    )
                }
            }

            TodayIntent.CreateFirstRoutine -> {
                effectChannel.trySend(TodayEffect.NavigateToCreateRoutine)
            }

            TodayIntent.OpenSafetyNotice -> {
                effectChannel.trySend(TodayEffect.OpenSafetyNotice)
            }

            TodayIntent.OpenProgress -> {
                effectChannel.trySend(TodayEffect.NavigateToProgress)
            }

            TodayIntent.RefreshTimeOfDay -> {
                val updatedGreeting = TimeOfDayGreeting.fromLocalHour(
                    Instant.fromEpochMilliseconds(currentTimeMillisProvider())
                        .toLocalDateTime(timeZone)
                        .hour,
                )
                mutableState.update { it.copy(greeting = updatedGreeting) }
            }
        }
    }

    private fun buildTodayState(
        activeRoutines: List<RoutineWithExercises>,
        recentSessions: List<SessionLog>,
    ): TodayState {
        val nowLocalDateTime = Instant.fromEpochMilliseconds(currentTimeMillisProvider())
            .toLocalDateTime(timeZone)
        val todayDate = nowLocalDateTime.date
        val todayEpochDay = todayDate.toEpochDays()
        val todayDayOfWeekIndex = todayDate.dayOfWeek.isoDayNumber - 1

        val completedEpochDays = recentSessions
            .map { session -> session.completedAtEpochMilliseconds.toLocalEpochDay() }
            .toSet()
        val todayCompletedCountsByRoutineId = recentSessions
            .filter { session -> session.completedAtEpochMilliseconds.toLocalEpochDay() == todayEpochDay }
            .groupingBy { it.routineId }
            .eachCount()

        val overviews = activeRoutines
            .map { routineWithExercises ->
                routineWithExercises.toRoutineOverview(
                    completedSessionsToday = todayCompletedCountsByRoutineId[routineWithExercises.routine.id] ?: 0,
                )
            }
            .sortedBy { it.isGoalMetToday }
        val remainingSessionsToday = overviews.sumOf { it.remainingSessionsToday }
        val phase = when {
            overviews.isEmpty() -> TodayScreenPhase.EMPTY_DAY_ONE
            remainingSessionsToday == 0 -> TodayScreenPhase.ALL_DONE_TODAY
            else -> TodayScreenPhase.ACTIVE_ROUTINES
        }

        val recoverySnapshot = buildRecoverySnapshot(
            recentSessions = recentSessions,
            todayEpochDay = todayEpochDay,
            todayDayOfWeekIndex = todayDayOfWeekIndex,
        )

        return TodayState(
            phase = phase,
            greeting = TimeOfDayGreeting.fromLocalHour(nowLocalDateTime.hour),
            streakDayCount = SessionLog.calculateCurrentStreakDays(
                completedEpochDays = completedEpochDays,
                todayEpochDay = todayEpochDay,
            ),
            remainingSessionsToday = remainingSessionsToday,
            weekDayStatuses = SessionLog.buildCurrentWeekStatuses(
                completedEpochDays = completedEpochDays,
                todayEpochDay = todayEpochDay,
                todayDayOfWeekIndex = todayDayOfWeekIndex,
            ),
            routines = overviews,
            recoverySnapshot = recoverySnapshot,
        )
    }

    private fun buildRecoverySnapshot(
        recentSessions: List<SessionLog>,
        todayEpochDay: Long,
        todayDayOfWeekIndex: Int,
    ): TodayRecoverySnapshot {
        val windowStartEpochDay = todayEpochDay - (RECOVERY_SNAPSHOT_WINDOW_DAYS - 1)
        val weekSessions = recentSessions
            .filter { session -> session.completedAtEpochMilliseconds.toLocalEpochDay() >= windowStartEpochDay }
            .sortedBy { it.completedAtEpochMilliseconds }

        val painScores = weekSessions.mapNotNull { it.painScore }
        val averageTenths = if (painScores.isNotEmpty()) {
            ((painScores.sum() * 10) + (painScores.size / 2)) / painScores.size
        } else {
            null
        }
        val painByEpochDay = weekSessions
            .filter { it.painScore != null }
            .groupBy { it.completedAtEpochMilliseconds.toLocalEpochDay() }
        val windowDays = RECOVERY_SNAPSHOT_WINDOW_DAYS.toInt()
        val dailyPainSlots = (0 until windowDays).map { offset ->
            val slotEpochDay = windowStartEpochDay + offset.toLong()
            val slotScores = painByEpochDay[slotEpochDay].orEmpty().mapNotNull { it.painScore }
            val slotAverageTenths = if (slotScores.isNotEmpty()) {
                ((slotScores.sum() * 10) + (slotScores.size / 2)) / slotScores.size
            } else {
                null
            }
            val daysBeforeToday = (windowDays - 1) - offset
            val daysInWeek = SessionLog.DAYS_IN_WEEK
            val dayOfWeekIndex = ((todayDayOfWeekIndex - daysBeforeToday) % daysInWeek + daysInWeek) % daysInWeek
            DailyPainSlot(
                dayOfWeekIndex = dayOfWeekIndex,
                isToday = slotEpochDay == todayEpochDay,
                averagePainScoreTenths = slotAverageTenths,
            )
        }
        return TodayRecoverySnapshot(
            sessionsLastSevenDays = weekSessions.size,
            averagePainScoreTenths = averageTenths,
            recentPainScores = painScores.takeLast(MAX_SNAPSHOT_BARS),
            dailyPainSlots = dailyPainSlots,
        )
    }

    private fun Long.toLocalEpochDay(): Long =
        Instant.fromEpochMilliseconds(this)
            .toLocalDateTime(timeZone)
            .date
            .toEpochDays()

    companion object {
        private const val RECENT_SESSIONS_LIMIT: Int = 90
        private const val RECOVERY_SNAPSHOT_WINDOW_DAYS: Long = 7L
        private const val MAX_SNAPSHOT_BARS: Int = 7
    }
}
