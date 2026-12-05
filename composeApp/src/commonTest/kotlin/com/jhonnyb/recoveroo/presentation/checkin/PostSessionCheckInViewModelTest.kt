package com.jhonnyb.recoveroo.presentation.checkin

import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.fakes.FakeSessionLogRepository
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState.Status
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PostSessionCheckInViewModelTest {

    private val completedSession = SessionLog(
        id = "completed-session",
        routineId = "morning-routine",
        startedAtEpochMilliseconds = 1_000L,
        completedAtEpochMilliseconds = 61_000L,
        totalDurationSeconds = 60,
        completedExercises = 2,
        totalExercises = 2,
    )
    private val otherSession = completedSession.copy(id = "other-session", painScore = 2)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun invalidScoresDoNotEnableSavingAndSafetyStartsAtFour() = runTest {
        val repository = CheckInRepository()
        val viewModel = createViewModel(repository)
        val effects = collectEffects(viewModel)

        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(0))
        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(6))
        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        assertEquals(PostSessionCheckInState(), viewModel.state.value)
        assertEquals(0, repository.writeAttempts)
        assertTrue(effects.isEmpty())

        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(3))
        assertTrue(viewModel.state.value.canSave)
        assertFalse(viewModel.state.value.isHighPain)
        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(4))
        assertTrue(viewModel.state.value.isHighPain)
        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(5))
        assertTrue(viewModel.state.value.isHighPain)
        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(1))
        assertFalse(viewModel.state.value.isHighPain)
        assertEquals(1, viewModel.state.value.painScore)
    }

    @Test
    fun savingWaitsForTheWriteAndIgnoresRepeatedActions() = runTest {
        val writeGate = CompletableDeferred<Unit>()
        val repository = CheckInRepository(beforeWrite = { writeGate.await() })
        val viewModel = createViewModel(repository)
        val effects = collectEffects(viewModel)

        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(4))
        viewModel.onIntent(PostSessionCheckInIntent.SelectFeeling(FeelingTag.STIFF))
        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        viewModel.onIntent(PostSessionCheckInIntent.Save)
        viewModel.onIntent(PostSessionCheckInIntent.Dismiss)
        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(2))
        assertEquals(Status.SAVING, viewModel.state.value.status)
        assertTrue(effects.isEmpty())
        assertEquals(listOf(completedSession, otherSession), repository.sessions.recordedSessions)

        writeGate.complete(Unit)
        runCurrent()
        viewModel.onIntent(PostSessionCheckInIntent.Dismiss)
        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        assertEquals(Status.FINISHED, viewModel.state.value.status)
        assertEquals(1, repository.writeAttempts)
        assertEquals(
            listOf(completedSession.copy(painScore = 4, feelingTag = FeelingTag.STIFF), otherSession),
            repository.sessions.recordedSessions,
        )
        assertEquals(listOf(PostSessionCheckInEffect.NavigateToToday), effects)
    }

    @Test
    fun failedWriteKeepsTheDraftAndRetryCanSaveWithoutAFeeling() = runTest {
        val repository = CheckInRepository(beforeWrite = { attempt -> check(attempt > 1) })
        val viewModel = createViewModel(repository)
        val effects = collectEffects(viewModel)

        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(1))
        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        assertEquals(PostSessionCheckInState(painScore = 1, status = Status.SAVE_FAILED), viewModel.state.value)
        assertTrue(viewModel.state.value.canSave)
        assertTrue(effects.isEmpty())
        assertEquals(listOf(completedSession, otherSession), repository.sessions.recordedSessions)

        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        assertEquals(2, repository.writeAttempts)
        assertEquals(listOf(completedSession.copy(painScore = 1), otherSession), repository.sessions.recordedSessions)
        assertEquals(listOf(PostSessionCheckInEffect.NavigateToToday), effects)
    }

    @Test
    fun dismissingDiscardsTheDraftAndLeavesTheCompletedSessionLogged() = runTest {
        val repository = CheckInRepository()
        val viewModel = createViewModel(repository)
        val effects = collectEffects(viewModel)

        viewModel.onIntent(PostSessionCheckInIntent.SelectPainScore(5))
        viewModel.onIntent(PostSessionCheckInIntent.SelectFeeling(FeelingTag.MANAGEABLE))
        viewModel.onIntent(PostSessionCheckInIntent.Dismiss)
        viewModel.onIntent(PostSessionCheckInIntent.Dismiss)
        viewModel.onIntent(PostSessionCheckInIntent.Save)
        runCurrent()

        assertEquals(Status.FINISHED, viewModel.state.value.status)
        assertEquals(0, repository.writeAttempts)
        assertEquals(listOf(completedSession, otherSession), repository.sessions.recordedSessions)
        assertEquals(listOf(PostSessionCheckInEffect.NavigateToToday), effects)
    }

    private fun createViewModel(repository: SessionLogRepository) =
        PostSessionCheckInViewModel(completedSession.id, repository)

    private fun TestScope.collectEffects(viewModel: PostSessionCheckInViewModel): List<PostSessionCheckInEffect> {
        val effects = mutableListOf<PostSessionCheckInEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { effects += it }
        }
        return effects
    }

    private inner class CheckInRepository(
        val sessions: FakeSessionLogRepository = FakeSessionLogRepository(listOf(completedSession, otherSession)),
        private val beforeWrite: suspend (attempt: Int) -> Unit = {},
    ) : SessionLogRepository by sessions {
        var writeAttempts = 0
            private set

        override suspend fun updateCheckIn(
            sessionLogId: String,
            painScore: Int?,
            feelingTag: FeelingTag?,
            notes: String?,
        ) {
            writeAttempts++
            beforeWrite(writeAttempts)
            sessions.updateCheckIn(sessionLogId, painScore, feelingTag, notes)
        }
    }
}
