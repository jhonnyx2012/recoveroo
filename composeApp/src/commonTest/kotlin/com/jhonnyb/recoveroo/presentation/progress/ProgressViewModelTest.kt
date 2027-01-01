package com.jhonnyb.recoveroo.presentation.progress

import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.fakes.FakeSessionLogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModelTest {
    private val toronto = TimeZone.of("America/Toronto")
    private val midnight = Instant.parse("2026-07-06T04:00:00Z")
    private lateinit var viewModel: ProgressViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun firstCompletionAndLaterCheckInUpdateTheSameProgressState() = runProgressTest {
        val history = FakeSessionLogRepository(routineNames = mapOf("routine" to "Morning recovery"))
        val session = sessionAt(midnight)
        createViewModel(history)
        val effects = mutableListOf<ProgressEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }

        viewModel.onIntent(ProgressIntent.GoToToday)
        assertEquals(ProgressState.Loading, viewModel.state.value)
        assertTrue(effects.isEmpty())
        runCurrent()

        assertEquals(ProgressState.Empty, viewModel.state.value)
        viewModel.onIntent(ProgressIntent.GoToToday)
        assertEquals(listOf<ProgressEffect>(ProgressEffect.NavigateToToday), effects)

        history.recordSession(session, emptyList())
        runCurrent()

        val skipped = readyProgress()
        assertEquals(1, skipped.currentStreakDays)
        assertEquals(1, skipped.sessionsInLastThirtyDays)
        assertEquals("Morning recovery", skipped.recentSessions.single().routineName)
        assertNull(skipped.painTrend.last().averagePainScore)

        history.updateCheckIn(session.id, 4, FeelingTag.STIFF, notes = null)
        runCurrent()

        val scored = readyProgress()
        assertEquals(4.0, scored.painTrend.last().averagePainScore)
        assertEquals(FeelingTag.STIFF, scored.recentSessions.single().feelingTag)
        assertEquals(1, scored.sessionsInLastThirtyDays)
        viewModel.onIntent(ProgressIntent.GoToToday)
        assertEquals(listOf<ProgressEffect>(ProgressEffect.NavigateToToday), effects)
    }

    @Test
    fun retryAfterReadFailureLoadsHistoryInsteadOfShowingAnEmptyState() = runProgressTest {
        val history = FakeSessionLogRepository(initialSessions = listOf(sessionAt(midnight)))
        var attempts = 0
        val repository = object : SessionLogRepository by history {
            override fun getProgressSessions(): Flow<List<ProgressSession>> {
                check(++attempts > 1) { "History unavailable" }
                return history.getProgressSessions()
            }
        }
        createViewModel(repository)
        val effects = mutableListOf<ProgressEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }
        runCurrent()

        assertEquals(ProgressState.ReadError, viewModel.state.value)
        viewModel.onIntent(ProgressIntent.GoToToday)
        assertTrue(effects.isEmpty())
        viewModel.onIntent(ProgressIntent.Refresh)
        assertEquals(ProgressState.Loading, viewModel.state.value)
        runCurrent()

        assertEquals(2, attempts)
        assertEquals(1, readyProgress().recentSessions.size)
    }

    @Test
    fun crossingLocalMidnightRollsTheWeekAndTrendWithoutAHistoryWrite() = runProgressTest {
        val start = midnight - 500.milliseconds
        val history = FakeSessionLogRepository(initialSessions = listOf(sessionAt(start, painScore = 2)))
        createViewModel(history, now = { start + testScheduler.currentTime.milliseconds })
        runCurrent()

        assertEquals(LocalDate(2026, 7, 5), readyProgress().currentWeek.last().date)
        assertTrue(readyProgress().currentWeek.last().isCompleted)
        assertEquals(2.0, readyProgress().painTrend.last().averagePainScore)

        advanceTimeBy(500)
        runCurrent()

        val nextDay = readyProgress()
        assertEquals(LocalDate(2026, 7, 6), nextDay.currentWeek.first().date)
        assertTrue(nextDay.currentWeek.first().isToday)
        assertFalse(nextDay.currentWeek.first().isCompleted)
        assertEquals(1, nextDay.currentStreakDays)
        assertNull(nextDay.painTrend.last().averagePainScore)
        assertEquals(2.0, nextDay.painTrend[12].averagePainScore)
    }

    @Test
    fun refreshRecalculatesCompletionDatesUsingTheCurrentDeviceTimeZone() = runProgressTest {
        var timeZone: TimeZone = TimeZone.UTC
        val session = sessionAt(midnight - 500.milliseconds, painScore = 3)
        createViewModel(
            FakeSessionLogRepository(initialSessions = listOf(session)),
            timeZoneProvider = { timeZone },
        )
        runCurrent()

        assertEquals(3.0, readyProgress().painTrend.last().averagePainScore)
        timeZone = toronto
        viewModel.onIntent(ProgressIntent.Refresh)
        runCurrent()

        assertFalse(readyProgress().currentWeek.first().isCompleted)
        assertNull(readyProgress().painTrend.last().averagePainScore)
        assertEquals(3.0, readyProgress().painTrend[12].averagePainScore)
    }

    @Test
    fun recentSessionsStartAtThreeAndPageInBatchesOfTenWithFourteenDayBodyFeelCounts() = runProgressTest {
        val sessions = (0 until 25).map { index ->
            val timestamp = midnight - (index * 86_400_000L).milliseconds
            val feeling = when (index % 3) {
                0 -> FeelingTag.GOOD
                1 -> FeelingTag.MANAGEABLE
                else -> FeelingTag.STIFF
            }
            SessionLog(
                id = "session-$index",
                routineId = "routine",
                startedAtEpochMilliseconds = timestamp.toEpochMilliseconds() - 10_000,
                completedAtEpochMilliseconds = timestamp.toEpochMilliseconds(),
                totalDurationSeconds = 10,
                completedExercises = 1,
                totalExercises = 1,
                painScore = 2,
                feelingTag = feeling,
            )
        }
        createViewModel(FakeSessionLogRepository(initialSessions = sessions))
        runCurrent()

        val initial = assertIs<ProgressState.Ready>(viewModel.state.value)
        assertEquals(3, initial.progress.recentSessions.size)
        assertEquals(25, initial.totalSessionCount)
        assertEquals(22, initial.remainingSessionCount)
        assertFalse(initial.canShowFewerSessions)
        // 14-day window contains indices 0..13: GOOD(0,3,6,9,12)=5, MANAGEABLE(1,4,7,10,13)=5, STIFF(2,5,8,11)=4
        assertEquals(BodyFeelingSummary(goodCount = 5, manageableCount = 5, stiffCount = 4), initial.bodyFeelingSummary)

        viewModel.onIntent(ProgressIntent.LoadMoreSessions)
        runCurrent()
        val afterFirstLoad = assertIs<ProgressState.Ready>(viewModel.state.value)
        assertEquals(13, afterFirstLoad.progress.recentSessions.size)
        assertEquals(12, afterFirstLoad.remainingSessionCount)
        assertTrue(afterFirstLoad.canShowFewerSessions)

        viewModel.onIntent(ProgressIntent.LoadMoreSessions)
        runCurrent()
        assertEquals(23, readyProgress().recentSessions.size)

        viewModel.onIntent(ProgressIntent.LoadMoreSessions)
        runCurrent()
        val allLoaded = assertIs<ProgressState.Ready>(viewModel.state.value)
        assertEquals(25, allLoaded.progress.recentSessions.size)
        assertEquals(0, allLoaded.remainingSessionCount)

        viewModel.onIntent(ProgressIntent.ShowFewerSessions)
        runCurrent()
        assertEquals(3, readyProgress().recentSessions.size)
    }

    private fun runProgressTest(test: suspend TestScope.() -> Unit) = runTest {
        try {
            test()
        } finally {
            if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
        }
    }

    private fun createViewModel(
        repository: SessionLogRepository,
        now: () -> Instant = { midnight },
        timeZoneProvider: () -> TimeZone = { toronto },
    ) {
        val clock = object : Clock {
            override fun now(): Instant = now.invoke()
        }
        viewModel = ProgressViewModel(repository, clock, timeZoneProvider)
    }

    private fun readyProgress() = assertIs<ProgressState.Ready>(viewModel.state.value).progress

    private fun sessionAt(completedAt: Instant, painScore: Int? = null) = SessionLog(
        id = "completed-session",
        routineId = "routine",
        startedAtEpochMilliseconds = completedAt.toEpochMilliseconds() - 10_000,
        completedAtEpochMilliseconds = completedAt.toEpochMilliseconds(),
        totalDurationSeconds = 10,
        completedExercises = 1,
        totalExercises = 1,
        painScore = painScore,
    )
}
