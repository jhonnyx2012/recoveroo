package com.jhonnyb.recoveroo.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

class ProgressViewModel(
    private val sessionLogRepository: SessionLogRepository,
    private val clock: Clock = Clock.System,
    private val timeZoneProvider: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : ViewModel() {

    private val mutableState = MutableStateFlow<ProgressState>(ProgressState.Loading)
    val state: StateFlow<ProgressState> = mutableState.asStateFlow()

    private val visibleSessionLimit = MutableStateFlow(ProgressState.INITIAL_VISIBLE_SESSION_COUNT)

    private val effectChannel = Channel<ProgressEffect>(Channel.BUFFERED)
    val effects: Flow<ProgressEffect> = effectChannel.receiveAsFlow()

    private var historyJob: Job? = null

    init {
        observeHistory()
    }

    fun onIntent(intent: ProgressIntent) {
        when (intent) {
            ProgressIntent.Refresh -> observeHistory()
            ProgressIntent.GoToToday -> {
                if (mutableState.value == ProgressState.Empty) {
                    effectChannel.trySend(ProgressEffect.NavigateToToday)
                }
            }

            ProgressIntent.LoadMoreSessions -> {
                visibleSessionLimit.update { current -> current + ProgressState.SESSION_PAGE_SIZE }
            }

            ProgressIntent.ShowFewerSessions -> {
                visibleSessionLimit.value = ProgressState.INITIAL_VISIBLE_SESSION_COUNT
            }
        }
    }

    private fun observeHistory() {
        historyJob?.cancel()
        if (mutableState.value == ProgressState.ReadError) {
            mutableState.value = ProgressState.Loading
        }
        historyJob = viewModelScope.launch {
            val history = flow { emitAll(sessionLogRepository.getProgressSessions()) }
            combine(history, localDays(), visibleSessionLimit) { sessions, (day, timeZone), sessionLimit ->
                if (sessions.isEmpty()) {
                    ProgressState.Empty
                } else {
                    ProgressState.Ready(
                        progress = SessionProgress.fromHistory(
                            sessions = sessions,
                            today = day,
                            timeZone = timeZone,
                            recentSessionLimit = sessionLimit,
                        ),
                        timeZone = timeZone,
                        totalSessionCount = sessions.size,
                        bodyFeelingSummary = computeWindowFeelingSummary(
                            sessions = sessions,
                            today = day,
                            timeZone = timeZone,
                        ),
                    )
                }
            }.catch {
                mutableState.value = ProgressState.ReadError
            }.collect { nextState ->
                mutableState.value = nextState
            }
        }
    }

    private fun computeWindowFeelingSummary(
        sessions: List<ProgressSession>,
        today: LocalDate,
        timeZone: TimeZone,
    ): BodyFeelingSummary {
        val windowStart = today.minus(SessionProgress.PAIN_TREND_DAYS - 1, DateTimeUnit.DAY)
        var good = 0
        var manageable = 0
        var stiff = 0
        sessions.forEach { session ->
            val sessionDate = Instant.fromEpochMilliseconds(session.completedAtEpochMilliseconds)
                .toLocalDateTime(timeZone)
                .date
            if (sessionDate in windowStart..today) {
                when (session.feelingTag) {
                    FeelingTag.GOOD -> good++
                    FeelingTag.MANAGEABLE -> manageable++
                    FeelingTag.STIFF -> stiff++
                    null -> Unit
                }
            }
        }
        return BodyFeelingSummary(
            goodCount = good,
            manageableCount = manageable,
            stiffCount = stiff,
        )
    }

    private fun localDays() = flow {
        while (true) {
            val now = clock.now()
            val timeZone = timeZoneProvider()
            val today = now.toLocalDateTime(timeZone).date
            emit(today to timeZone)

            val nextDayStart = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
            delay((nextDayStart - clock.now()).coerceAtLeast(1.milliseconds))
        }
    }
}
