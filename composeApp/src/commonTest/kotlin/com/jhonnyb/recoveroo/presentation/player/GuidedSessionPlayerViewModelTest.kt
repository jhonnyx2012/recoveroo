package com.jhonnyb.recoveroo.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import com.jhonnyb.recoveroo.fakes.FakeAudioCueService
import com.jhonnyb.recoveroo.fakes.FakeMediaAssetLocator
import com.jhonnyb.recoveroo.fakes.FakeRoutineRepository
import com.jhonnyb.recoveroo.fakes.FakeSessionAudioCueScriptResolver
import com.jhonnyb.recoveroo.fakes.FakeSessionLogRepository
import com.jhonnyb.recoveroo.fakes.FakeUserPreferencesRepository
import com.jhonnyb.recoveroo.fakes.RecordedAudioCue
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GuidedSessionPlayerViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createPlayerViewModel(
        routineRepository: FakeRoutineRepository,
        sessionLogRepository: FakeSessionLogRepository = FakeSessionLogRepository(),
        userPreferencesRepository: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
        audioCueService: FakeAudioCueService = FakeAudioCueService(),
        mediaAssetLocator: FakeMediaAssetLocator = FakeMediaAssetLocator(),
        routineIdentifier: String? = "routine-1",
        currentTimeMillisProvider: () -> Long = { 1_700_000_000_000L },
    ): GuidedSessionPlayerViewModel = GuidedSessionPlayerViewModel(
        routineRepository = routineRepository,
        sessionLogRepository = sessionLogRepository,
        userPreferencesRepository = userPreferencesRepository,
        audioCueService = audioCueService,
        audioCueScriptResolver = FakeSessionAudioCueScriptResolver(),
        mediaAssetLocator = mediaAssetLocator,
        routineIdentifier = routineIdentifier,
        currentTimeMillisProvider = currentTimeMillisProvider,
        ioDispatcher = Dispatchers.Main,
    )

    private fun bilateralFirstDetail(
        targetRepetitions: Int = 2,
        sets: Int = 1,
        holdSeconds: Int = 2,
        repetitionPaceSeconds: Float? = 6.0f,
        practitionerNote: String? = "Keep pelvis level",
    ): RoutineExerciseDetail = RoutineExerciseDetail(
        routineExercise = RoutineExercise(
            id = "re-1",
            routineId = "routine-1",
            exerciseId = "ex-bird-dog",
            orderIndex = 0,
            mode = ExerciseExecutionMode.REPETITIONS,
            targetRepetitions = targetRepetitions,
            holdSeconds = holdSeconds,
            sets = sets,
            repetitionPaceSeconds = repetitionPaceSeconds,
            practitionerNote = practitionerNote,
        ),
        exercise = Exercise(
            id = "ex-bird-dog",
            name = "Bird Dog",
            bodyArea = BodyArea.LOWER_BACK,
            mediaKey = ExerciseMediaKeys.BIRD_DOG,
            audioCueKey = "cue_bird_dog",
            isBilateral = true,
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 8,
            defaultSets = 2,
            defaultHoldSeconds = 2,
            defaultRepetitionPaceSeconds = 6.0f,
            cues = emptyList(),
        ),
    )

    private fun unilateralSecondDetail(
        id: String = "re-2",
        exerciseId: String = "ex-glute-bridge",
        targetRepetitions: Int = 1,
        sets: Int = 1,
        holdSeconds: Int = 2,
        repetitionPaceSeconds: Float? = 6.0f,
    ): RoutineExerciseDetail = RoutineExerciseDetail(
        routineExercise = RoutineExercise(
            id = id,
            routineId = "routine-1",
            exerciseId = exerciseId,
            orderIndex = 1,
            mode = ExerciseExecutionMode.REPETITIONS,
            targetRepetitions = targetRepetitions,
            holdSeconds = holdSeconds,
            sets = sets,
            repetitionPaceSeconds = repetitionPaceSeconds,
        ),
        exercise = Exercise(
            id = exerciseId,
            name = "Glute Bridge",
            bodyArea = BodyArea.HIPS_GLUTES,
            mediaKey = ExerciseMediaKeys.GLUTE_BRIDGE,
            audioCueKey = "cue_glute_bridge",
            isBilateral = false,
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 10,
            defaultSets = 2,
            defaultHoldSeconds = 2,
            defaultRepetitionPaceSeconds = 6.0f,
            cues = emptyList(),
        ),
    )

    private fun samplePersistedRoutine(
        id: String = "routine-1",
        name: String = "Lower Back Recovery",
        breakDurationSeconds: Int = 8,
        exercises: List<RoutineExerciseDetail> = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
    ): RoutineWithExercises = RoutineWithExercises(
        routine = Routine(
            id = id,
            name = name,
            dailyTargetCount = 2,
            breakDurationSeconds = breakDurationSeconds,
            createdAtEpochMilliseconds = 1_700_000_000_000L,
        ),
        exercises = exercises,
    )

    @Test
    fun loadsPersistedRoutineWithSavedParametersAndStartsInUpNextBreak() {
        val routine = samplePersistedRoutine(
            name = "Morning Lumbar Plan",
            breakDurationSeconds = 10,
            exercises = listOf(
                bilateralFirstDetail(
                    targetRepetitions = 6,
                    sets = 2,
                    holdSeconds = 4,
                    repetitionPaceSeconds = 7.0f,
                    practitionerNote = "  Move slowly on left side  ",
                ),
            ),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )
        val initialState = viewModel.state.value

        assertFalse(initialState.isLoading)
        assertNull(initialState.loadError)
        assertEquals("Morning Lumbar Plan", initialState.routineName)
        assertEquals(GuidedPlayerMode.BREAK, initialState.mode)
        assertTrue(initialState.isUpNextBreak)
        assertFalse(initialState.isBetweenSetsRest)
        assertFalse(initialState.isControlsVisible)
        assertFalse(initialState.isPaused)
        assertEquals(0, initialState.currentExerciseIndex)
        assertEquals(10, initialState.breakDurationSeconds)
        assertEquals(13, initialState.remainingBreakSeconds)
        assertEquals(1, initialState.exercises.size)
        val loadedExercise = initialState.currentExercise
        assertEquals("ex-bird-dog", loadedExercise.exerciseId)
        assertEquals("Bird Dog", loadedExercise.exerciseName)
        assertEquals(6, loadedExercise.targetRepetitions)
        assertEquals(2, loadedExercise.sets)
        assertEquals(4, loadedExercise.holdSeconds)
        assertEquals(7.0f, loadedExercise.repetitionPaceSeconds)
        assertEquals("Move slowly on left side", loadedExercise.practitionerNote)
    }

    @Test
    fun missingRoutineSurfacesNotFoundErrorIgnoresPlaybackAndAllowsExit() = runTest {
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(emptyList()),
            sessionLogRepository = fakeSessionLogRepository,
            routineIdentifier = "missing-routine",
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(GuidedSessionLoadError.ROUTINE_NOT_FOUND, state.loadError)
        assertTrue(state.exercises.isEmpty())

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedSessionLoadError.ROUTINE_NOT_FOUND, viewModel.state.value.loadError)
        assertTrue(fakeSessionLogRepository.recordedSessions.isEmpty())

        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun emptyPersistedRoutineSurfacesRoutineEmptyErrorAndAllowsExit() = runTest {
        val emptyRoutine = samplePersistedRoutine(
            name = "Empty Rehab Plan",
            exercises = emptyList(),
        )
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(emptyRoutine)),
            sessionLogRepository = fakeSessionLogRepository,
        )

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(GuidedSessionLoadError.ROUTINE_EMPTY, state.loadError)
        assertEquals("Empty Rehab Plan", state.routineName)
        assertTrue(state.exercises.isEmpty())
        assertTrue(fakeSessionLogRepository.recordedSessions.isEmpty())

        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun bilateralExerciseCompletesAndPersistsSessionLogWithApprovedAudioCues() = runTest {
        var nowMillis = 1_700_000_000_000L
        val fakeAudio = FakeAudioCueService()
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val routine = samplePersistedRoutine(
            name = "Lower Back Recovery",
            breakDurationSeconds = 5,
            exercises = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = fakeAudio,
            currentTimeMillisProvider = { nowMillis },
        )

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)

        // Rep 1 -> Rep 2 on Left Side (silent rep progression)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(2, viewModel.state.value.currentRepetition)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)

        // Rep 2 completes Left Side -> enters 5s Switch Sides for Right Side
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.SWITCH_SIDES, viewModel.state.value.mode)
        assertEquals(ExerciseSide.RIGHT, viewModel.state.value.currentSide)
        assertEquals(5, viewModel.state.value.remainingSwitchSidesSeconds)

        // 5 ticks end Switch Sides (4 silent, 3, 2, 1, Go) -> Active Right Side
        repeat(5) { viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond) }
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertEquals(ExerciseSide.RIGHT, viewModel.state.value.currentSide)

        // Complete Right Side (2 reps) -> enters Break preloading Exercise 2
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)
        assertEquals(5, viewModel.state.value.remainingBreakSeconds)
        assertEquals(ExerciseSide.LEFT, viewModel.state.value.currentSide)

        // Advance clock by 95 seconds and finish last exercise -> persists SessionLog & emits real sessionLogId
        nowMillis += 95_000L
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        val expectedSessionId = "session-routine-1-$nowMillis"
        val effect = viewModel.effects.first()
        assertEquals(
            GuidedSessionPlayerEffect.NavigateToPostSessionCheckIn(
                sessionLogId = expectedSessionId,
                routineName = "Lower Back Recovery",
            ),
            effect,
        )
        assertEquals(
            listOf(
                RecordedAudioCue(
                    "",
                    "Starting Lower Back Recovery routine. Get into position.\nUp next: Bird Dog. 2 reps per side.",
                    null,
                ),
                RecordedAudioCue("", "Let's go. Perform Bird Dog with steady control.", null),
                RecordedAudioCue(AudioCueKeys.REP_COMPLETE, null, null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_GO, "Switch sides.", null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, null, null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, null, null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, null, null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_GO, null, null),
                RecordedAudioCue(AudioCueKeys.REP_COMPLETE, null, null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_GO, "Up next: Glute Bridge. 1 rep.", null),
                RecordedAudioCue("", "Let's go. Perform Glute Bridge with steady control.", null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_GO, "Session complete. Great job taking care of yourself.", null),
            ),
            fakeAudio.playedCues,
        )

        assertEquals(1, fakeSessionLogRepository.recordedSessions.size)
        val savedSession = fakeSessionLogRepository.recordedSessions.single()
        assertEquals(expectedSessionId, savedSession.id)
        assertEquals("routine-1", savedSession.routineId)
        assertEquals(95, savedSession.totalDurationSeconds)
        assertEquals(2, savedSession.completedExercises)
        assertEquals(2, savedSession.totalExercises)

        val savedExercises = fakeSessionLogRepository.exerciseLogsForSession(expectedSessionId)
        assertEquals(2, savedExercises.size)
        assertEquals("ex-bird-dog", savedExercises[0].exerciseId)
        assertEquals(1, savedExercises[0].completedSets)
        assertEquals(2, savedExercises[0].completedRepetitionsOrSeconds)
        assertFalse(savedExercises[0].skipped)
        assertEquals("ex-glute-bridge", savedExercises[1].exerciseId)
        assertEquals(1, savedExercises[1].completedSets)
        assertEquals(1, savedExercises[1].completedRepetitionsOrSeconds)
        assertFalse(savedExercises[1].skipped)
    }

    @Test
    fun naturalCountdownFiresThreeTwoOneGoChimesOnlyWhileSkipBreakPlaysLetsGoVoice() {
        val fakeAudio = FakeAudioCueService()
        val preferencesRepo = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                selectedVoiceIdsByLanguage = mapOf(AppLanguage.ENGLISH to "en-us-calm-voice"),
            ),
        )
        val routine = samplePersistedRoutine(
            name = "Morning Flow",
            breakDurationSeconds = 5,
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 1, sets = 2)),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            userPreferencesRepository = preferencesRepo,
            audioCueService = fakeAudio,
        )

        // Start session announcement includes routine + first exercise using selected voice
        assertEquals(
            RecordedAudioCue(
                cueKey = "",
                spokenText = "Starting Morning Flow routine. Get into position.\nUp next: Glute Bridge. 1 rep.",
                voiceId = "en-us-calm-voice",
            ),
            fakeAudio.playedCues.single(),
        )
        assertEquals(10, viewModel.state.value.remainingBreakSeconds)

        // 10s -> 4s (silent), 4s -> 3s (tick), 3s -> 2s (tick), 2s -> 1s (tick), 1s -> 0s (Go chime only!)
        repeat(10) { viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond) }
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)

        val countdownCues = fakeAudio.playedCues.drop(1)
        assertEquals(
            listOf(
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
                RecordedAudioCue(
                    AudioCueKeys.COUNTDOWN_GO,
                    spokenText = "Perform Glute Bridge with steady control.",
                    voiceId = "en-us-calm-voice",
                ),
            ),
            countdownCues,
        )

        // Rep & Hold peak cues remain strictly silent
        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.HOLD,
                remainingHoldSeconds = 2,
                elapsedMilliseconds = 2_000L,
            ),
        )
        assertEquals(5, fakeAudio.playedCues.size)

        // Active exercise final 3-2-1 visual countdown fires deduped countdown ticks
        viewModel.onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(3))
        viewModel.onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(3))
        viewModel.onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(2))
        viewModel.onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(1))
        assertEquals(
            listOf(
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
                RecordedAudioCue(AudioCueKeys.COUNTDOWN_TICK, spokenText = null, voiceId = null),
            ),
            fakeAudio.playedCues.takeLast(3),
        )

        // Complete Set 1 -> Finish beep chained into Between-Sets Rest voice cue
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(
            RecordedAudioCue(
                cueKey = AudioCueKeys.COUNTDOWN_GO,
                spokenText = "Short rest before set 2.",
                voiceId = "en-us-calm-voice",
            ),
            fakeAudio.playedCues.last(),
        )

        // Skip-Break plays Voice-Only "Let's go."
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(
            RecordedAudioCue(
                cueKey = "",
                spokenText = "Let's go.",
                voiceId = "en-us-calm-voice",
            ),
            fakeAudio.playedCues.last(),
        )
    }

    @Test
    fun togglingBackgroundAmbientMidSessionPersistsPreferenceAndRespectsPauseLifecycle() {
        val fakeAudio = FakeAudioCueService()
        val preferencesRepo = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                backgroundAudioMode = BackgroundAudioMode.EXTERNAL_OR_SILENCE,
            ),
        )
        val routine = samplePersistedRoutine(
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 1, sets = 1)),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            userPreferencesRepository = preferencesRepo,
            audioCueService = fakeAudio,
        )

        assertFalse(viewModel.state.value.isBuiltInAmbientEnabled)
        assertFalse(fakeAudio.isAmbientEnabled)

        // Toggle Ambient ON mid-session -> persists to UserPreferences & starts playback
        viewModel.onIntent(GuidedSessionPlayerIntent.ToggleBackgroundAmbient)
        assertTrue(viewModel.state.value.isBuiltInAmbientEnabled)
        assertEquals(
            BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            preferencesRepo.currentPreferences.backgroundAudioMode,
        )
        assertTrue(fakeAudio.isAmbientEnabled)

        // Pause suspends ambient; resume restores ambient
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertFalse(fakeAudio.isAmbientEnabled)
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(fakeAudio.isAmbientEnabled)

        // Opening Info Sheet suspends ambient; dismissing restores it
        viewModel.onIntent(GuidedSessionPlayerIntent.OpenInfoSheet)
        assertFalse(fakeAudio.isAmbientEnabled)
        viewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
        assertTrue(fakeAudio.isAmbientEnabled)

        // Finishing session stops ambient cleanly while keeping persisted user preference ON
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertFalse(fakeAudio.isAmbientEnabled)
        assertEquals(
            BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
            preferencesRepo.currentPreferences.backgroundAudioMode,
        )
    }

    @Test
    fun skippingFirstExerciseRecordsSkippedEntryWhileCompletingSecondRecordsCompleted() = runTest {
        var nowMillis = 1_700_000_000_000L
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val routine = samplePersistedRoutine(
            breakDurationSeconds = 5,
            exercises = listOf(bilateralFirstDetail(), unilateralSecondDetail()),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            sessionLogRepository = fakeSessionLogRepository,
            currentTimeMillisProvider = { nowMillis },
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)

        nowMillis += 30_000L
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        val savedSession = fakeSessionLogRepository.recordedSessions.single()
        assertEquals(1, savedSession.completedExercises)
        assertEquals(2, savedSession.totalExercises)

        val exerciseLogs = fakeSessionLogRepository.exerciseLogsForSession(savedSession.id)
        assertEquals(2, exerciseLogs.size)
        assertTrue(exerciseLogs[0].skipped)
        assertFalse(exerciseLogs[1].skipped)
    }

    @Test
    fun openingInfoSheetAutoPausesAndDismissingRestoresPreviousPlaybackState() {
        val routine = samplePersistedRoutine(exercises = listOf(bilateralFirstDetail()))
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )

        assertFalse(viewModel.state.value.isPaused)
        viewModel.onIntent(GuidedSessionPlayerIntent.OpenInfoSheet)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isInfoSheetVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
        assertFalse(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isInfoSheetVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)
        viewModel.onIntent(GuidedSessionPlayerIntent.OpenInfoSheet)
        assertFalse(viewModel.state.value.isControlsVisible)
        viewModel.onIntent(GuidedSessionPlayerIntent.DismissInfoSheet)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)
    }

    @Test
    fun pausedSessionKeepsTransportOverlayLockedUntilResumed() {
        val routine = samplePersistedRoutine(exercises = listOf(bilateralFirstDetail()))
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertFalse(viewModel.state.value.isControlsVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.ToggleControls)
        assertTrue(viewModel.state.value.isControlsVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)

        // Tapping stage or triggering auto-hide while paused must not dismiss the overlay
        viewModel.onIntent(GuidedSessionPlayerIntent.ToggleControls)
        assertTrue(viewModel.state.value.isControlsVisible)
        viewModel.onIntent(GuidedSessionPlayerIntent.HideControls)
        assertTrue(viewModel.state.value.isControlsVisible)

        // Resuming immediately dismisses the overlay and allows toggling controls again
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertFalse(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isControlsVisible)
        viewModel.onIntent(GuidedSessionPlayerIntent.ToggleControls)
        assertTrue(viewModel.state.value.isControlsVisible)
        viewModel.onIntent(GuidedSessionPlayerIntent.ToggleControls)
        assertFalse(viewModel.state.value.isControlsVisible)
    }

    @Test
    fun requestingEarlyExitAutoPausesAndRestoresStateOnDismissOrExitsWithoutLoggingOnConfirm() = runTest {
        val fakeSessionLogRepository = FakeSessionLogRepository()
        val fakeAudio = FakeAudioCueService()
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            sessionLogRepository = fakeSessionLogRepository,
            audioCueService = fakeAudio,
            userPreferencesRepository = FakeUserPreferencesRepository(
                initialPreferences = UserPreferences(
                    backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
                ),
            ),
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertFalse(viewModel.state.value.isPaused)
        assertTrue(fakeAudio.isAmbientEnabled)

        // Request exit while playing -> auto-pauses, stops ambient, opens dialog
        viewModel.onIntent(GuidedSessionPlayerIntent.RequestExitSession)
        assertTrue(viewModel.state.value.isExitConfirmationVisible)
        assertTrue(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isControlsVisible)
        assertFalse(fakeAudio.isAmbientEnabled)

        // Keep Going -> restores playing state & ambient
        viewModel.onIntent(GuidedSessionPlayerIntent.DismissExitConfirmation)
        assertFalse(viewModel.state.value.isExitConfirmationVisible)
        assertFalse(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isControlsVisible)
        assertTrue(fakeAudio.isAmbientEnabled)

        // Pause first, then request exit -> dismissing restores paused locked overlay
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.RequestExitSession)
        assertTrue(viewModel.state.value.isExitConfirmationVisible)
        assertFalse(viewModel.state.value.isControlsVisible)

        viewModel.onIntent(GuidedSessionPlayerIntent.DismissExitConfirmation)
        assertFalse(viewModel.state.value.isExitConfirmationVisible)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)

        // Confirming End Session emits NavigateBack without logging a completed session
        viewModel.onIntent(GuidedSessionPlayerIntent.RequestExitSession)
        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
        assertTrue(fakeSessionLogRepository.recordedSessions.isEmpty())
    }

    @Test
    fun phaseChangesRespectMinimumOneSecondCalmInterval() {
        val routine = samplePersistedRoutine(exercises = listOf(bilateralFirstDetail()))
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)

        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.HOLD,
                remainingHoldSeconds = 2,
                elapsedMilliseconds = 1_500L,
            ),
        )
        assertEquals(ExercisePhase.HOLD, viewModel.state.value.currentPhase)
        assertEquals(2, viewModel.state.value.remainingHoldSeconds)

        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.RETURN,
                remainingHoldSeconds = 0,
                elapsedMilliseconds = 1_900L,
            ),
        )
        assertEquals(ExercisePhase.HOLD, viewModel.state.value.currentPhase)

        viewModel.onIntent(
            GuidedSessionPlayerIntent.UpdatePlaybackPhase(
                phase = ExercisePhase.RETURN,
                remainingHoldSeconds = 0,
                elapsedMilliseconds = 2_550L,
            ),
        )
        assertEquals(ExercisePhase.RETURN, viewModel.state.value.currentPhase)
    }

    @Test
    fun addBreakTimeExtendsRemainingAndTotalBreakDuration() {
        val routine = samplePersistedRoutine(breakDurationSeconds = 5)
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertEquals(5, viewModel.state.value.remainingBreakSeconds)

        viewModel.onIntent(GuidedSessionPlayerIntent.AddBreakTime)
        assertEquals(10, viewModel.state.value.remainingBreakSeconds)
        assertEquals(10, viewModel.state.value.totalBreakSeconds)
    }

    @Test
    fun previousExerciseAtFirstIndexStaysSafelyClamped() {
        val routine = samplePersistedRoutine()
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.PreviousExercise)
        assertEquals(0, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentRepetition)
    }

    @Test
    fun sessionAndExerciseDurationsAccountForBilateralSwitchSidesAndDefaultEightSecondBreaks() {
        val routine = samplePersistedRoutine(breakDurationSeconds = 8)
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )
        val initialState = viewModel.state.value

        assertEquals(8, initialState.breakDurationSeconds)
        assertEquals(29, initialState.exercises[0].totalDurationSeconds(8))
        assertEquals(6, initialState.exercises[1].totalDurationSeconds(8))
        // Total matches exact real-time duration including 11s initial intro break + 8s second break = 54s
        assertEquals(54, initialState.totalSessionDurationSeconds)
        assertEquals(54, initialState.remainingSessionSeconds(currentCycleProgress = 0f))
        assertEquals(0f, initialState.currentExerciseProgressFraction(currentCycleProgress = 0f), 0.001f)

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        val activeState = viewModel.state.value
        assertEquals(40, activeState.remainingSessionSeconds(currentCycleProgress = 0.5f))
        assertEquals(9f, activeState.remainingActiveSideSeconds(currentCycleProgress = 0.5f), 0.01f)

        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(3f, viewModel.state.value.remainingActiveSideSeconds(currentCycleProgress = 0.5f), 0.01f)
    }

    @Test
    fun multiSetExerciseEntersBetweenSetsBreakBeforeAdvancingToNextExercise() {
        val multiSetDetail = unilateralSecondDetail(
            id = "re-multi-set",
            exerciseId = "ex-multi-set",
            targetRepetitions = 2,
            sets = 2,
            repetitionPaceSeconds = 5.0f,
        )
        val routine = samplePersistedRoutine(
            breakDurationSeconds = 8,
            exercises = listOf(multiSetDetail, unilateralSecondDetail()),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
        )

        assertEquals(28, viewModel.state.value.exercises[0].totalDurationSeconds(8))
        assertEquals(53, viewModel.state.value.totalSessionDurationSeconds)

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertTrue(viewModel.state.value.isBetweenSetsBreak)
        assertTrue(viewModel.state.value.isBetweenSetsRest)
        assertFalse(viewModel.state.value.isUpNextBreak)
        assertEquals(0, viewModel.state.value.currentExerciseIndex)
        assertEquals(2, viewModel.state.value.currentSet)
        assertEquals(1, viewModel.state.value.currentRepetition)

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isBetweenSetsBreak)
        assertFalse(viewModel.state.value.isBetweenSetsRest)
        assertFalse(viewModel.state.value.isUpNextBreak)
        assertEquals(2, viewModel.state.value.currentSet)

        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isBetweenSetsBreak)
        assertFalse(viewModel.state.value.isBetweenSetsRest)
        assertTrue(viewModel.state.value.isUpNextBreak)
        assertEquals(1, viewModel.state.value.currentExerciseIndex)
        assertEquals(1, viewModel.state.value.currentSet)
    }

    @Test
    fun loadingRoutineResolvesBundledVideoPathsAndLeavesMissingOnesNullForAnimationFallback() {
        val fakeLocator = FakeMediaAssetLocator(
            videoPathByMediaKey = mapOf(
                ExerciseMediaKeys.BIRD_DOG to "asset:///videos/${ExerciseMediaKeys.BIRD_DOG}.mp4",
            ),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            mediaAssetLocator = fakeLocator,
        )

        assertEquals(
            "asset:///videos/${ExerciseMediaKeys.BIRD_DOG}.mp4",
            viewModel.state.value.currentExerciseVideoPath,
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.NextExercise)
        assertNull(viewModel.state.value.currentExerciseVideoPath)
        assertEquals(
            listOf(ExerciseMediaKeys.BIRD_DOG, ExerciseMediaKeys.GLUTE_BRIDGE),
            fakeLocator.requestedMediaKeys,
        )
    }

    @Test
    fun exitingSessionEarlyReleasesAudioCueServiceOnViewModelClear() {
        val fakeAudio = FakeAudioCueService()
        val store = ViewModelStore()
        val viewModel = createStoredViewModel(store) {
            createPlayerViewModel(
                routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
                audioCueService = fakeAudio,
            )
        }

        viewModel.onIntent(GuidedSessionPlayerIntent.ExitSession)
        assertFalse(fakeAudio.isReleased)

        store.clear()
        assertTrue(fakeAudio.isReleased)
    }

    @Test
    fun completingSessionPreservesSessionCompleteChimeWhenViewModelClears() {
        val fakeAudio = FakeAudioCueService()
        val store = ViewModelStore()
        val singleExerciseRoutine = samplePersistedRoutine(
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 1, sets = 1)),
        )
        val viewModel = createStoredViewModel(store) {
            createPlayerViewModel(
                routineRepository = FakeRoutineRepository(listOf(singleExerciseRoutine)),
                audioCueService = fakeAudio,
            )
        }

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(
            "Session complete. Great job taking care of yourself.",
            fakeAudio.playedCues.last().spokenText,
        )

        store.clear()
        assertFalse(fakeAudio.isReleased)
    }

    @Test
    fun pauseForBackgroundPausesActiveSessionShowsControlsAndStopsAmbient() {
        val fakeAudio = FakeAudioCueService()
        val preferencesRepository = FakeUserPreferencesRepository(
            UserPreferences(backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            userPreferencesRepository = preferencesRepository,
            audioCueService = fakeAudio,
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isPaused)
        assertFalse(viewModel.state.value.isControlsVisible)
        assertTrue(fakeAudio.isAmbientEnabled)

        viewModel.onIntent(GuidedSessionPlayerIntent.PauseForBackground)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)
        assertFalse(fakeAudio.isAmbientEnabled)

        // Calling PauseForBackground again while already paused is a no-op
        viewModel.onIntent(GuidedSessionPlayerIntent.PauseForBackground)
        assertTrue(viewModel.state.value.isPaused)
        assertTrue(viewModel.state.value.isControlsVisible)
    }

    @Test
    fun pauseForBackgroundFreezesBreakCountdownAndSkipBreakResumesUnpaused() {
        val fakeAudio = FakeAudioCueService()
        val preferencesRepository = FakeUserPreferencesRepository(
            UserPreferences(backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            userPreferencesRepository = preferencesRepository,
            audioCueService = fakeAudio,
        )

        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        val remainingBeforePause = viewModel.state.value.remainingBreakSeconds

        viewModel.onIntent(GuidedSessionPlayerIntent.PauseForBackground)
        assertTrue(viewModel.state.value.isPaused)
        assertFalse(fakeAudio.isAmbientEnabled)

        // Ticking while paused must not advance the break countdown
        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(remainingBeforePause, viewModel.state.value.remainingBreakSeconds)

        // Tapping Start Now (SkipBreak) clears paused state and resumes ambient playback
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isPaused)
        assertTrue(fakeAudio.isAmbientEnabled)
    }

    @Test
    fun pauseForBackgroundFreezesSwitchSidesCountdown() {
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        // Complete 2 reps on LEFT side of bilateral exercise to enter SWITCH_SIDES
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.SWITCH_SIDES, viewModel.state.value.mode)
        val remainingBeforePause = viewModel.state.value.remainingSwitchSidesSeconds

        viewModel.onIntent(GuidedSessionPlayerIntent.PauseForBackground)
        assertTrue(viewModel.state.value.isPaused)

        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(remainingBeforePause, viewModel.state.value.remainingSwitchSidesSeconds)

        viewModel.onIntent(GuidedSessionPlayerIntent.StartNextSide)
        assertEquals(GuidedPlayerMode.ACTIVE, viewModel.state.value.mode)
        assertFalse(viewModel.state.value.isPaused)
    }

    @Test
    fun recordSessionFailureOnFinishFallsBackToNavigateBackWithoutCrashing() = runTest {
        val failingSessionLogRepository = FakeSessionLogRepository(shouldFailOnRecord = true)
        val singleExerciseRoutine = samplePersistedRoutine(
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 1, sets = 1)),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(singleExerciseRoutine)),
            sessionLogRepository = failingSessionLogRepository,
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)

        assertEquals(GuidedSessionPlayerEffect.NavigateBack, viewModel.effects.first())
    }

    @Test
    fun togglePausePausesAndResumesBreakAndSwitchSidesWithoutLosingRemainingSeconds() {
        val fakeAudio = FakeAudioCueService()
        val preferencesRepository = FakeUserPreferencesRepository(
            UserPreferences(backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(samplePersistedRoutine())),
            userPreferencesRepository = preferencesRepository,
            audioCueService = fakeAudio,
        )

        // Pause during initial Up Next BREAK
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        val initialBreakSeconds = viewModel.state.value.remainingBreakSeconds
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        assertFalse(fakeAudio.isAmbientEnabled)

        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(initialBreakSeconds, viewModel.state.value.remainingBreakSeconds)

        // Resume during Up Next BREAK
        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertFalse(viewModel.state.value.isPaused)
        assertTrue(fakeAudio.isAmbientEnabled)
        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(initialBreakSeconds - 1, viewModel.state.value.remainingBreakSeconds)

        // Enter SWITCH_SIDES and pause/resume there too
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.SWITCH_SIDES, viewModel.state.value.mode)
        val switchSeconds = viewModel.state.value.remainingSwitchSidesSeconds

        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertTrue(viewModel.state.value.isPaused)
        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(switchSeconds, viewModel.state.value.remainingSwitchSidesSeconds)

        viewModel.onIntent(GuidedSessionPlayerIntent.TogglePause)
        assertFalse(viewModel.state.value.isPaused)
        viewModel.onIntent(GuidedSessionPlayerIntent.TickTimerSecond)
        assertEquals(switchSeconds - 1, viewModel.state.value.remainingSwitchSidesSeconds)
    }

    @Test
    fun exerciseInstructionIsSpokenAfterLetsGoOnFirstStartOnlyAndNotRepeatedOnRightSideOrNextSet() {
        val fakeAudio = FakeAudioCueService()
        val twoSetBilateralRoutine = samplePersistedRoutine(
            exercises = listOf(bilateralFirstDetail(targetRepetitions = 2, sets = 2)),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(twoSetBilateralRoutine)),
            audioCueService = fakeAudio,
        )

        // First start via SkipBreak: "Let's go." followed by exercise instruction
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(
            RecordedAudioCue(
                cueKey = "",
                spokenText = "Let's go. Perform Bird Dog with steady control.",
                voiceId = null,
            ),
            fakeAudio.playedCues.last(),
        )

        // Rep 1 -> Rep 2 emits subtle REP_COMPLETE chime
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(
            RecordedAudioCue(cueKey = AudioCueKeys.REP_COMPLETE, spokenText = null, voiceId = null),
            fakeAudio.playedCues.last(),
        )

        // Complete Left side -> SWITCH_SIDES -> StartNextSide (Right side): NO instruction repeat
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.SWITCH_SIDES, viewModel.state.value.mode)
        viewModel.onIntent(GuidedSessionPlayerIntent.StartNextSide)
        assertEquals(
            RecordedAudioCue(cueKey = "", spokenText = "Let's go.", voiceId = null),
            fakeAudio.playedCues.last(),
        )

        // Complete Right side -> Between-Sets Rest -> Set 2 SkipBreak: NO instruction repeat
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(GuidedPlayerMode.BREAK, viewModel.state.value.mode)
        assertTrue(viewModel.state.value.isBetweenSetsRest)
        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        assertEquals(
            RecordedAudioCue(cueKey = "", spokenText = "Let's go.", voiceId = null),
            fakeAudio.playedCues.last(),
        )
    }

    @Test
    fun repCompleteCueIsSuppressedDuringFinalThreeSecondCountdown() {
        val fakeAudio = FakeAudioCueService()
        val routine = samplePersistedRoutine(
            exercises = listOf(unilateralSecondDetail(targetRepetitions = 3, sets = 1)),
        )
        val viewModel = createPlayerViewModel(
            routineRepository = FakeRoutineRepository(listOf(routine)),
            audioCueService = fakeAudio,
        )

        viewModel.onIntent(GuidedSessionPlayerIntent.SkipBreak)
        // Trigger final 3-2-1 countdown beep
        viewModel.onIntent(GuidedSessionPlayerIntent.ActiveCountdownSecond(3))
        val cuesBeforeRep = fakeAudio.playedCues.size

        viewModel.onIntent(GuidedSessionPlayerIntent.CompleteRepetitionCycle)
        assertEquals(cuesBeforeRep, fakeAudio.playedCues.size)
    }

    private fun createStoredViewModel(
        store: ViewModelStore,
        factory: () -> GuidedSessionPlayerViewModel,
    ): GuidedSessionPlayerViewModel {
        val provider = ViewModelProvider.create(
            store = store,
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T =
                    factory() as T
            },
        )
        return provider[GuidedSessionPlayerViewModel::class]
    }
}
