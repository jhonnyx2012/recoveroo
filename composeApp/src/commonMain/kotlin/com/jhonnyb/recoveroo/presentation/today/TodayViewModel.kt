package com.jhonnyb.recoveroo.presentation.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExerciseSummary
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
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

        val overviews = activeRoutines.map { routineWithExercises ->
            routineWithExercises.toRoutineOverview(
                completedSessionsToday = todayCompletedCountsByRoutineId[routineWithExercises.routine.id] ?: 0,
            )
        }
        val remainingSessionsToday = overviews.sumOf { it.remainingSessionsToday }
        val phase = when {
            overviews.isEmpty() -> TodayScreenPhase.EMPTY_DAY_ONE
            remainingSessionsToday == 0 -> TodayScreenPhase.ALL_DONE_TODAY
            else -> TodayScreenPhase.ACTIVE_ROUTINES
        }

        val recoverySnapshot = buildRecoverySnapshot(
            recentSessions = recentSessions,
            todayEpochDay = todayEpochDay,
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
    ): TodayRecoverySnapshot? {
        val windowStartEpochDay = todayEpochDay - (RECOVERY_SNAPSHOT_WINDOW_DAYS - 1)
        val weekSessions = recentSessions
            .filter { session -> session.completedAtEpochMilliseconds.toLocalEpochDay() >= windowStartEpochDay }
            .sortedBy { it.completedAtEpochMilliseconds }
        if (weekSessions.isEmpty()) return null

        val painScores = weekSessions.mapNotNull { it.painScore }
        val averageTenths = if (painScores.isNotEmpty()) {
            ((painScores.sum() * 10) + (painScores.size / 2)) / painScores.size
        } else {
            null
        }
        return TodayRecoverySnapshot(
            sessionsLastSevenDays = weekSessions.size,
            averagePainScoreTenths = averageTenths,
            recentPainScores = painScores.takeLast(MAX_SNAPSHOT_BARS),
        )
    }

    private fun Long.toLocalEpochDay(): Long =
        Instant.fromEpochMilliseconds(this)
            .toLocalDateTime(timeZone)
            .date
            .toEpochDays()

    private fun RoutineWithExercises.toRoutineOverview(
        completedSessionsToday: Int,
    ): RoutineOverview = RoutineOverview(
        identifier = routine.id,
        name = routine.name,
        estimatedMinutes = estimatedDurationMinutes,
        breakDurationSeconds = routine.breakDurationSeconds,
        completedSessionsToday = completedSessionsToday,
        dailyTargetSessions = routine.dailyTargetCount,
        exercises = exercises.mapIndexed { index, detail ->
            val routineExercise = detail.routineExercise
            val targetValue = when (routineExercise.mode) {
                ExerciseExecutionMode.TIMED_HOLD -> routineExercise.holdSeconds
                ExerciseExecutionMode.REPETITIONS -> routineExercise.targetRepetitions
            }
            ExerciseSummary(
                orderNumber = index + 1,
                title = detail.exercise.name,
                targetDescription = formatTargetDescription(detail),
                mediaKey = detail.exercise.mediaKey,
                mode = routineExercise.mode,
                isBilateral = detail.exercise.isBilateral,
                targetValue = targetValue,
                sets = routineExercise.sets,
            )
        },
        requiredEquipment = ExerciseChoreographyCatalog.requiredEquipmentForMediaKeys(
            exercises.map { it.exercise.mediaKey },
        ),
    )

    private fun formatTargetDescription(detail: RoutineExerciseDetail): String {
        val routineExercise = detail.routineExercise
        val baseLabel = when (routineExercise.mode) {
            ExerciseExecutionMode.TIMED_HOLD -> if (detail.exercise.isBilateral) {
                "${routineExercise.holdSeconds}s / side"
            } else {
                "${routineExercise.holdSeconds} sec"
            }

            ExerciseExecutionMode.REPETITIONS -> if (detail.exercise.isBilateral) {
                "${routineExercise.targetRepetitions} / side"
            } else {
                "${routineExercise.targetRepetitions} reps"
            }
        }
        return if (routineExercise.sets > 1) {
            "$baseLabel · ${routineExercise.sets} sets"
        } else {
            baseLabel
        }
    }

    companion object {
        private const val RECENT_SESSIONS_LIMIT: Int = 90
        private const val RECOVERY_SNAPSHOT_WINDOW_DAYS: Long = 7L
        private const val MAX_SNAPSHOT_BARS: Int = 7
    }
}
