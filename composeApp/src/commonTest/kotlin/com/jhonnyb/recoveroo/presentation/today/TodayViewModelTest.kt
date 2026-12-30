package com.jhonnyb.recoveroo.presentation.today

import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.RoutineExerciseDetail
import com.jhonnyb.recoveroo.domain.model.RoutineWithExercises
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus
import com.jhonnyb.recoveroo.fakes.FakeRoutineRepository
import com.jhonnyb.recoveroo.fakes.FakeSessionLogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    // Friday, 2026-11-27 12:00:00 UTC
    private val fridayNoonUtcMillis: Long =
        LocalDate(2026, 11, 27).atTime(12, 0).toInstant(TimeZone.UTC).toEpochMilliseconds()
    private val millisPerDay: Long = 86_400_000L

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun noActiveRoutinesRendersEmptyDayOnePhaseWithZeroStreak() = runTest {
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(),
            sessionLogRepository = FakeSessionLogRepository(),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )

        val state = viewModel.state.value
        assertEquals(TodayScreenPhase.EMPTY_DAY_ONE, state.phase)
        assertEquals(0, state.streakDayCount)
        assertEquals(0, state.remainingSessionsToday)
        assertTrue(state.routines.isEmpty())
    }

    @Test
    fun activeRoutinesWithPartialSessionsComputeRemainingSessionsStreakAndWeekDots() = runTest {
        val backRoutine = sampleRoutineWithExercises(id = "routine-back", name = "Lower Back", dailyTarget = 2)
        val shoulderRoutine = sampleRoutineWithExercises(id = "routine-shoulder", name = "Shoulders", dailyTarget = 1)
        val sessions = listOf(
            sampleSessionLog(id = "s-mon", routineId = "routine-back", completedAt = fridayNoonUtcMillis - 4 * millisPerDay),
            sampleSessionLog(id = "s-tue", routineId = "routine-back", completedAt = fridayNoonUtcMillis - 3 * millisPerDay),
            sampleSessionLog(id = "s-wed", routineId = "routine-back", completedAt = fridayNoonUtcMillis - 2 * millisPerDay),
            sampleSessionLog(id = "s-thu", routineId = "routine-back", completedAt = fridayNoonUtcMillis - 1 * millisPerDay),
            sampleSessionLog(id = "s-fri", routineId = "routine-back", completedAt = fridayNoonUtcMillis),
        )
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(backRoutine, shoulderRoutine)),
            sessionLogRepository = FakeSessionLogRepository(initialSessions = sessions),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )

        val state = viewModel.state.value
        assertEquals(TodayScreenPhase.ACTIVE_ROUTINES, state.phase)
        assertEquals(5, state.streakDayCount)
        assertEquals(2, state.remainingSessionsToday) // 1 left on back + 1 left on shoulder
        assertEquals("1 / 2", state.routines[0].dailyProgressBadge)
        assertEquals("0 / 1", state.routines[1].dailyProgressBadge)
        assertEquals(
            listOf(
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.COMPLETED,
                WeekDayStatus.TODAY_DONE,
                WeekDayStatus.UPCOMING,
                WeekDayStatus.UPCOMING,
            ),
            state.weekDayStatuses,
        )
    }

    @Test
    fun undoneRoutinesSortAheadOfCompletedRoutinesAndBuildSevenDailyPainSlots() = runTest {
        val doneRoutine = sampleRoutineWithExercises(id = "routine-done", name = "Morning Mobility", dailyTarget = 1)
        val pendingRoutine = sampleRoutineWithExercises(id = "routine-pending", name = "Evening Wind-Down", dailyTarget = 1)
        val sessions = listOf(
            sampleSessionLog(id = "s-mon", routineId = "routine-done", completedAt = fridayNoonUtcMillis - 4 * millisPerDay)
                .copy(painScore = 4),
            sampleSessionLog(id = "s-fri", routineId = "routine-done", completedAt = fridayNoonUtcMillis)
                .copy(painScore = 2),
        )
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(doneRoutine, pendingRoutine)),
            sessionLogRepository = FakeSessionLogRepository(initialSessions = sessions),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )

        val state = viewModel.state.value
        assertEquals(listOf("routine-pending", "routine-done"), state.routines.map { it.identifier })
        val slots = state.recoverySnapshot?.dailyPainSlots.orEmpty()
        assertEquals(7, slots.size)
        // Friday today -> rolling 7 days: Sa(5), Su(6), Mo(0), Tu(1), We(2), Th(3), Fr(4, isToday=true)
        assertEquals(listOf(5, 6, 0, 1, 2, 3, 4), slots.map { it.dayOfWeekIndex })
        assertTrue(slots.last().isToday)
        assertEquals(40, slots[2].averagePainScoreTenths) // Monday
        assertEquals(20, slots[6].averagePainScoreTenths) // Friday (today)
        assertEquals(null, slots[0].averagePainScoreTenths)
    }

    @Test
    fun activeRoutineWithZeroSessionsStillBuildsEmptySevenDayRecoverySnapshot() = runTest {
        val routine = sampleRoutineWithExercises(id = "routine-back", name = "Daily Recovery", dailyTarget = 2)
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )

        val state = viewModel.state.value
        assertEquals(TodayScreenPhase.ACTIVE_ROUTINES, state.phase)
        assertEquals(0, state.streakDayCount)
        val snapshot = state.recoverySnapshot
        assertTrue(snapshot != null)
        assertEquals(0, snapshot.sessionsLastSevenDays)
        assertEquals(null, snapshot.averagePainScoreTenths)
        assertEquals(7, snapshot.dailyPainSlots.size)
        assertTrue(snapshot.dailyPainSlots.all { it.averagePainScoreTenths == null })
        assertTrue(snapshot.dailyPainSlots.last().isToday)
    }

    @Test
    fun meetingAllDailyTargetsTransitionsToAllDoneTodayPhase() = runTest {
        val routine = sampleRoutineWithExercises(id = "routine-back", name = "Lower Back", dailyTarget = 1)
        val todaySession = sampleSessionLog(
            id = "s-today",
            routineId = "routine-back",
            completedAt = fridayNoonUtcMillis,
        )
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(routine)),
            sessionLogRepository = FakeSessionLogRepository(initialSessions = listOf(todaySession)),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )

        val state = viewModel.state.value
        assertEquals(TodayScreenPhase.ALL_DONE_TODAY, state.phase)
        assertEquals(0, state.remainingSessionsToday)
        assertEquals(1, state.streakDayCount)
        assertTrue(state.routines.first().isGoalMetToday)
    }

    @Test
    fun intentsEmitNavigationAndSafetyEffectsAndGuardEmptyRoutines() = runTest {
        val playableRoutine = sampleRoutineWithExercises(id = "routine-back", name = "Lower Back", dailyTarget = 1)
        val emptyRoutine = RoutineWithExercises(
            routine = Routine(
                id = "routine-empty",
                name = "Empty",
                dailyTargetCount = 1,
                breakDurationSeconds = 5,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = emptyList(),
        )
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(initialRoutines = listOf(playableRoutine, emptyRoutine)),
            sessionLogRepository = FakeSessionLogRepository(),
            currentTimeMillisProvider = { fridayNoonUtcMillis },
            timeZone = TimeZone.UTC,
        )
        val emittedEffects = mutableListOf<TodayEffect>()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(TodayIntent.StartSession("routine-empty"))
        viewModel.onIntent(TodayIntent.StartSession("routine-back"))
        viewModel.onIntent(TodayIntent.CreateFirstRoutine)
        viewModel.onIntent(TodayIntent.OpenSafetyNotice)

        assertEquals(
            listOf(
                TodayEffect.NavigateToGuidedSession("routine-back"),
                TodayEffect.NavigateToCreateRoutine,
                TodayEffect.OpenSafetyNotice,
            ),
            emittedEffects,
        )
        collector.cancel()
    }

    private fun sampleRoutineWithExercises(
        id: String,
        name: String,
        dailyTarget: Int,
    ): RoutineWithExercises {
        val exercise = Exercise(
            id = "ex-$id",
            name = "Bird Dog",
            bodyArea = BodyArea.CORE,
            mediaKey = "bird_dog",
            audioCueKey = "cue_bird_dog",
            isBilateral = true,
            defaultMode = ExerciseExecutionMode.REPETITIONS,
            defaultRepetitions = 8,
            defaultSets = 2,
            defaultHoldSeconds = 3,
            defaultRepetitionPaceSeconds = 5.5f,
            cues = emptyList(),
        )
        return RoutineWithExercises(
            routine = Routine(
                id = id,
                name = name,
                dailyTargetCount = dailyTarget,
                breakDurationSeconds = 5,
                createdAtEpochMilliseconds = 1_000L,
            ),
            exercises = listOf(
                RoutineExerciseDetail(
                    routineExercise = RoutineExercise(
                        id = "re-$id",
                        routineId = id,
                        exerciseId = exercise.id,
                        orderIndex = 0,
                        mode = ExerciseExecutionMode.REPETITIONS,
                        targetRepetitions = 8,
                        holdSeconds = 3,
                        sets = 2,
                    ),
                    exercise = exercise,
                ),
            ),
        )
    }

    private fun sampleSessionLog(
        id: String,
        routineId: String,
        completedAt: Long,
    ): SessionLog = SessionLog(
        id = id,
        routineId = routineId,
        startedAtEpochMilliseconds = completedAt - 300_000L,
        completedAtEpochMilliseconds = completedAt,
        totalDurationSeconds = 300,
        completedExercises = 4,
        totalExercises = 4,
    )

    @Test
    fun greetingResolvesMorningAfternoonAndEveningBoundariesCorrectly() {
        assertEquals(TimeOfDayGreeting.EVENING, TimeOfDayGreeting.fromLocalHour(4))
        assertEquals(TimeOfDayGreeting.MORNING, TimeOfDayGreeting.fromLocalHour(5))
        assertEquals(TimeOfDayGreeting.MORNING, TimeOfDayGreeting.fromLocalHour(11))
        assertEquals(TimeOfDayGreeting.AFTERNOON, TimeOfDayGreeting.fromLocalHour(12))
        assertEquals(TimeOfDayGreeting.AFTERNOON, TimeOfDayGreeting.fromLocalHour(16))
        assertEquals(TimeOfDayGreeting.EVENING, TimeOfDayGreeting.fromLocalHour(17))
        assertEquals(TimeOfDayGreeting.EVENING, TimeOfDayGreeting.fromLocalHour(0))
    }

    @Test
    fun refreshTimeOfDayUpdatesGreetingAndOpenProgressEmitsNavigationEffect() = runTest {
        var currentTimeMillis = 1_704_103_200_000L // 2024-01-01T10:00:00Z (morning)
        val viewModel = TodayViewModel(
            routineRepository = FakeRoutineRepository(
                listOf(sampleRoutineWithExercises(id = "routine-1", name = "Lower Back", dailyTarget = 2)),
            ),
            sessionLogRepository = FakeSessionLogRepository(
                listOf(
                    sampleSessionLog(id = "s1", routineId = "routine-1", completedAt = currentTimeMillis)
                        .copy(painScore = 3),
                ),
            ),
            currentTimeMillisProvider = { currentTimeMillis },
            timeZone = kotlinx.datetime.TimeZone.UTC,
        )

        assertEquals(TimeOfDayGreeting.MORNING, viewModel.state.value.greeting)
        assertEquals(1, viewModel.state.value.recoverySnapshot?.sessionsLastSevenDays)
        assertEquals(30, viewModel.state.value.recoverySnapshot?.averagePainScoreTenths)

        currentTimeMillis += 9 * 3_600_000L // 19:00 UTC (evening)
        viewModel.onIntent(TodayIntent.RefreshTimeOfDay)
        assertEquals(TimeOfDayGreeting.EVENING, viewModel.state.value.greeting)

        viewModel.onIntent(TodayIntent.OpenProgress)
        assertEquals(TodayEffect.NavigateToProgress, viewModel.effects.first())
    }
}
