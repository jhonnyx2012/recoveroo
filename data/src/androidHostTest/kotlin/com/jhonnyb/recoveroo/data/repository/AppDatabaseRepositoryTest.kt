package com.jhonnyb.recoveroo.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.jhonnyb.recoveroo.data.local.database.AppDatabase
import com.jhonnyb.recoveroo.data.mapper.toEntity
import com.jhonnyb.recoveroo.domain.model.BodyArea
import com.jhonnyb.recoveroo.domain.model.Exercise
import com.jhonnyb.recoveroo.domain.model.ExerciseEquipment
import com.jhonnyb.recoveroo.domain.model.ExerciseExecutionMode
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.Routine
import com.jhonnyb.recoveroo.domain.model.RoutineExercise
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppDatabaseRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var exerciseCatalogRepository: RoomExerciseCatalogRepository
    private lateinit var routineRepository: RoomRoutineRepository
    private lateinit var sessionLogRepository: RoomSessionLogRepository

    @BeforeTest
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<AppDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
        exerciseCatalogRepository = RoomExerciseCatalogRepository(database.exerciseDao())
        routineRepository = RoomRoutineRepository(database.routineDao(), database.exerciseDao())
        sessionLogRepository = RoomSessionLogRepository(database.sessionLogDao())
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun exerciseCatalogFiltersByBodyAreaSearchesCaseInsensitivelyAndPreservesCues() = runTest {
        seedSampleExercises()

        val allExercises = exerciseCatalogRepository.getAllExercises()
        assertEquals(listOf("Bird Dog", "Cat-Cow", "Glute Bridge"), allExercises.map { it.name })

        val lowerBack = exerciseCatalogRepository.getExercisesByBodyArea(BodyArea.LOWER_BACK)
        assertEquals(listOf("ex-bird-dog", "ex-cat-cow"), lowerBack.map { it.id })

        val searchMatches = exerciseCatalogRepository.searchExercises("  bridge ")
        assertEquals(listOf("ex-glute-bridge"), searchMatches.map { it.id })

        val blankSearchReturnsAll = exerciseCatalogRepository.searchExercises("   ")
        assertEquals(3, blankSearchReturnsAll.size)

        val fetched = exerciseCatalogRepository.getExerciseById("ex-cat-cow")
        assertNotNull(fetched)
        assertEquals(listOf("Move slowly with breath", "Keep neck neutral"), fetched.cues)
        assertEquals(4.5f, fetched.defaultRepetitionPaceSeconds)
    }

    @Test
    fun exerciseCatalogQueriesByFamilyOrdersDefaultFirstAndRoundTripsMultiEquipmentAndElbowArea() = runTest {
        database.exerciseDao().upsertAll(
            listOf(
                Exercise(
                    id = "ex-hamstring-bridge",
                    name = "Hamstring Bridge",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    mediaKey = "hamstring_bridge",
                    audioCueKey = "cue_hamstring_bridge",
                    isBilateral = false,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 5,
                    defaultSets = 1,
                    defaultHoldSeconds = 3,
                    defaultRepetitionPaceSeconds = 6.0f,
                    cues = listOf("Dig heels softly"),
                    familyId = "fam-glute-bridge",
                    variantLabel = "Hamstring",
                    isDefaultFamilyVariant = false,
                    requiredEquipment = listOf(ExerciseEquipment.FOAM_ROLLER, ExerciseEquipment.FLOOR_MAT),
                ).toEntity(),
                Exercise(
                    id = "ex-glute-bridge",
                    name = "Glute Bridge",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    mediaKey = "glute_bridge",
                    audioCueKey = "cue_glute_bridge",
                    isBilateral = false,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 6,
                    defaultSets = 1,
                    defaultHoldSeconds = 3,
                    defaultRepetitionPaceSeconds = 6.0f,
                    cues = listOf("Press through heels"),
                    familyId = "fam-glute-bridge",
                    variantLabel = "Standard",
                    isDefaultFamilyVariant = true,
                    requiredEquipment = listOf(ExerciseEquipment.FLOOR_MAT),
                ).toEntity(),
                Exercise(
                    id = "ex-wrist-curl",
                    name = "Wrist Flexor Curl",
                    bodyArea = BodyArea.ELBOW_WRIST_HAND,
                    mediaKey = "wrist_flexor_curl",
                    audioCueKey = "cue_wrist_flexor_curl",
                    isBilateral = true,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 10,
                    defaultSets = 2,
                    defaultHoldSeconds = 1,
                    defaultRepetitionPaceSeconds = 3.5f,
                    cues = listOf("Support forearm on thigh"),
                    familyId = "fam-wrist-curl",
                    variantLabel = "Flexor",
                    isDefaultFamilyVariant = true,
                    requiredEquipment = listOf(
                        ExerciseEquipment.DUMBBELLS,
                        ExerciseEquipment.CHAIR_OR_BENCH,
                        ExerciseEquipment.DUMBBELLS,
                    ),
                ).toEntity(),
            ),
        )

        val bridgeFamily = exerciseCatalogRepository.getExercisesByFamilyId("fam-glute-bridge")
        assertEquals(listOf("ex-glute-bridge", "ex-hamstring-bridge"), bridgeFamily.map { it.id })
        assertEquals("Standard", bridgeFamily[0].variantLabel)
        assertEquals(
            listOf(ExerciseEquipment.FLOOR_MAT, ExerciseEquipment.FOAM_ROLLER),
            bridgeFamily[1].requiredEquipment,
        )

        assertTrue(exerciseCatalogRepository.getExercisesByFamilyId("   ").isEmpty())
        assertTrue(exerciseCatalogRepository.getExercisesByFamilyId("missing-family").isEmpty())

        val elbowExercises = exerciseCatalogRepository.getExercisesByBodyArea(BodyArea.ELBOW_WRIST_HAND)
        assertEquals(listOf("ex-wrist-curl"), elbowExercises.map { it.id })
        assertEquals(
            listOf(ExerciseEquipment.CHAIR_OR_BENCH, ExerciseEquipment.DUMBBELLS),
            elbowExercises.single().requiredEquipment,
        )
    }

    @Test
    fun routineSaveReplacesOrderedExercisesArchiveExcludesFromActiveAndDeleteCascades() = runTest {
        seedSampleExercises()

        val routine = Routine(
            id = "routine-morning",
            name = "Morning Spine",
            dailyTargetCount = 2,
            breakDurationSeconds = 5,
            createdAtEpochMilliseconds = 1_000L,
        )
        routineRepository.saveRoutine(
            routine = routine,
            exercises = listOf(
                RoutineExercise(
                    id = "re-2",
                    routineId = routine.id,
                    exerciseId = "ex-glute-bridge",
                    orderIndex = 10,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 10,
                    holdSeconds = 3,
                    sets = 2,
                    repetitionPaceSeconds = 6.0f,
                    practitionerNote = "Squeeze glutes gently",
                ),
                RoutineExercise(
                    id = "re-1",
                    routineId = routine.id,
                    exerciseId = "ex-cat-cow",
                    orderIndex = 1,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 6,
                    holdSeconds = 2,
                    sets = 2,
                    practitionerNote = null,
                ),
            ),
        )

        val saved = routineRepository.getRoutineById(routine.id)
        assertNotNull(saved)
        assertEquals(listOf("ex-cat-cow", "ex-glute-bridge"), saved.exercises.map { it.exercise.id })
        assertEquals(listOf(0, 1), saved.exercises.map { it.routineExercise.orderIndex })
        assertEquals("Squeeze glutes gently", saved.exercises[1].routineExercise.practitionerNote)
        assertEquals(6.0f, saved.exercises[1].routineExercise.repetitionPaceSeconds)

        // Updating routine replaces exercise list cleanly
        routineRepository.saveRoutine(
            routine = routine.copy(name = "Morning Spine Updated", breakDurationSeconds = 10),
            exercises = listOf(
                RoutineExercise(
                    id = "re-3",
                    routineId = routine.id,
                    exerciseId = "ex-bird-dog",
                    orderIndex = 0,
                    mode = ExerciseExecutionMode.REPETITIONS,
                    targetRepetitions = 8,
                    holdSeconds = 5,
                    sets = 3,
                ),
            ),
        )

        val activeAfterUpdate = routineRepository.getActiveRoutines().first()
        assertEquals(1, activeAfterUpdate.size)
        assertEquals("Morning Spine Updated", activeAfterUpdate.single().routine.name)
        assertEquals(listOf("ex-bird-dog"), activeAfterUpdate.single().exercises.map { it.exercise.id })

        // Archiving excludes from active routines while preserving direct lookup
        routineRepository.archiveRoutine(routine.id)
        assertTrue(routineRepository.getActiveRoutines().first().isEmpty())
        assertTrue(routineRepository.getRoutineById(routine.id)?.routine?.isArchived == true)

        // Deleting cascades to routine_exercises
        routineRepository.deleteRoutine(routine.id)
        assertNull(routineRepository.getRoutineById(routine.id))
        assertTrue(database.routineDao().getRoutineExercises(routine.id).isEmpty())
    }

    @Test
    fun sessionLogsRecordExerciseEntriesUpdateCheckInAndFilterByRoutineAndDate() = runTest {
        seedSampleExercises()

        val routine = Routine(
            id = "routine-evening",
            name = "Evening Unwind",
            dailyTargetCount = 1,
            breakDurationSeconds = 5,
            createdAtEpochMilliseconds = 1_000L,
        )
        routineRepository.saveRoutine(routine, emptyList())

        val olderSession = SessionLog(
            id = "session-1",
            routineId = routine.id,
            startedAtEpochMilliseconds = 10_000L,
            completedAtEpochMilliseconds = 20_000L,
            totalDurationSeconds = 300,
            completedExercises = 2,
            totalExercises = 2,
            painScore = null,
            feelingTag = null,
            notes = null,
        )
        val newerSession = SessionLog(
            id = "session-2",
            routineId = routine.id,
            startedAtEpochMilliseconds = 50_000L,
            completedAtEpochMilliseconds = 60_000L,
            totalDurationSeconds = 420,
            completedExercises = 2,
            totalExercises = 2,
            painScore = 2,
            feelingTag = FeelingTag.GOOD,
            notes = "Felt loose",
        )

        sessionLogRepository.recordSession(
            sessionLog = olderSession,
            exerciseLogs = listOf(
                SessionExerciseLog(
                    id = "sel-1",
                    sessionLogId = olderSession.id,
                    exerciseId = "ex-cat-cow",
                    completedSets = 2,
                    completedRepetitionsOrSeconds = 10,
                    skipped = false,
                ),
            ),
        )
        sessionLogRepository.recordSession(newerSession, emptyList())

        val recent = sessionLogRepository.getRecentSessions(limit = 10).first()
        assertEquals(listOf("session-2", "session-1"), recent.map { it.id })

        val sinceMidpoint = sessionLogRepository.getSessionsSince(startEpochMilliseconds = 30_000L).first()
        assertEquals(listOf("session-2"), sinceMidpoint.map { it.id })

        val loggedExercises = database.sessionLogDao().getExerciseLogsForSession("session-1")
        assertEquals(1, loggedExercises.size)
        assertEquals("ex-cat-cow", loggedExercises.single().exerciseId)

        sessionLogRepository.updateCheckIn(
            sessionLogId = "session-1",
            painScore = 4,
            feelingTag = FeelingTag.STIFF,
            notes = "Mild tightness on left side",
        )
        val updatedOlder = sessionLogRepository.getSessionsForRoutine(routine.id).first()
            .first { it.id == "session-1" }
        assertEquals(
            olderSession.copy(painScore = 4, feelingTag = FeelingTag.STIFF, notes = "Mild tightness on left side"),
            updatedOlder,
        )
        assertTrue(updatedOlder.isHighPainCheckIn)
        assertEquals(loggedExercises, database.sessionLogDao().getExerciseLogsForSession(olderSession.id))
        assertEquals(
            listOf(newerSession, updatedOlder),
            sessionLogRepository.getRecentSessions().first(),
        )

        assertFailsWith<IllegalArgumentException> {
            sessionLogRepository.updateCheckIn(
                sessionLogId = "session-1",
                painScore = 6,
                feelingTag = null,
                notes = null,
            )
        }
    }

    @Test
    fun updatingCheckInForMissingSessionFailsWithoutCreatingHistory() = runTest {
        assertFailsWith<IllegalStateException> {
            sessionLogRepository.updateCheckIn(
                sessionLogId = "missing-session",
                painScore = 3,
                feelingTag = null,
                notes = null,
            )
        }

        assertTrue(sessionLogRepository.getRecentSessions().first().isEmpty())
    }

    @Test
    fun progressHistoryUpdatesOnCompletionAndCheckInAndKeepsArchivedRoutineNames() = runTest {
        val routine = Routine(
            id = "archived-routine",
            name = "Evening recovery",
            dailyTargetCount = 1,
            breakDurationSeconds = 5,
            createdAtEpochMilliseconds = 1_000L,
        )
        routineRepository.saveRoutine(routine, emptyList())
        val older = SessionLog(
            id = "first-completion",
            routineId = routine.id,
            startedAtEpochMilliseconds = 2_000L,
            completedAtEpochMilliseconds = 12_000L,
            totalDurationSeconds = 10,
            completedExercises = 1,
            totalExercises = 1,
        )
        val newer = older.copy(
            id = "latest-completion",
            startedAtEpochMilliseconds = 20_000L,
            completedAtEpochMilliseconds = 30_000L,
        )
        sessionLogRepository.recordSession(older, emptyList())
        routineRepository.archiveRoutine(routine.id)

        val updates = Channel<List<ProgressSession>>(Channel.BUFFERED)
        backgroundScope.launch {
            sessionLogRepository.getProgressSessions().collect { updates.send(it) }
        }
        val olderRow = ProgressSession(older.id, routine.name, older.completedAtEpochMilliseconds, null, null)
        val newerRow = ProgressSession(newer.id, routine.name, newer.completedAtEpochMilliseconds, null, null)
        assertEquals(listOf(olderRow), updates.receive())

        sessionLogRepository.recordSession(newer, emptyList())
        assertEquals(listOf(newerRow, olderRow), updates.receive())

        sessionLogRepository.updateCheckIn(newer.id, 3, FeelingTag.GOOD, notes = null)
        assertEquals(listOf(newerRow.copy(painScore = 3, feelingTag = FeelingTag.GOOD), olderRow), updates.receive())
    }

    private suspend fun seedSampleExercises() {
        database.exerciseDao().upsertAll(
            listOf(
                Exercise(
                    id = "ex-cat-cow",
                    name = "Cat-Cow",
                    bodyArea = BodyArea.LOWER_BACK,
                    mediaKey = "cat_cow",
                    audioCueKey = "cue_cat_cow",
                    isBilateral = false,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 6,
                    defaultSets = 2,
                    defaultHoldSeconds = 2,
                    defaultRepetitionPaceSeconds = 4.5f,
                    cues = listOf("Move slowly with breath", "Keep neck neutral"),
                ).toEntity(),
                Exercise(
                    id = "ex-bird-dog",
                    name = "Bird Dog",
                    bodyArea = BodyArea.LOWER_BACK,
                    mediaKey = "bird_dog",
                    audioCueKey = "cue_bird_dog",
                    isBilateral = true,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 8,
                    defaultSets = 2,
                    defaultHoldSeconds = 5,
                    defaultRepetitionPaceSeconds = 7.0f,
                    cues = listOf("Brace core gently", "Keep hips level"),
                ).toEntity(),
                Exercise(
                    id = "ex-glute-bridge",
                    name = "Glute Bridge",
                    bodyArea = BodyArea.HIPS_GLUTES,
                    mediaKey = "glute_bridge",
                    audioCueKey = "cue_glute_bridge",
                    isBilateral = false,
                    defaultMode = ExerciseExecutionMode.REPETITIONS,
                    defaultRepetitions = 10,
                    defaultSets = 3,
                    defaultHoldSeconds = 3,
                    defaultRepetitionPaceSeconds = 5.0f,
                    cues = listOf("Drive through heels"),
                ).toEntity(),
            ),
        )
    }
}
