package com.jhonnyb.recoveroo.presentation.player

import com.jhonnyb.recoveroo.domain.model.GuidedExerciseItem
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog

internal data class ExerciseCompletionRecord(
    val completedSets: Int,
    val completedRepetitionsOrSeconds: Int,
    val skipped: Boolean,
)

internal data class BuiltSessionLogPayload(
    val sessionLog: SessionLog,
    val exerciseLogs: List<SessionExerciseLog>,
)

internal fun buildSessionLogPayload(
    routineId: String,
    exercises: List<GuidedExerciseItem>,
    exerciseRecordsByIndex: Map<Int, ExerciseCompletionRecord>,
    startedAtEpochMilliseconds: Long,
    completedAtEpochMilliseconds: Long,
): BuiltSessionLogPayload {
    val safeCompletedAt = completedAtEpochMilliseconds.coerceAtLeast(startedAtEpochMilliseconds)
    val totalDurationSeconds = ((safeCompletedAt - startedAtEpochMilliseconds) / 1_000L)
        .toInt()
        .coerceAtLeast(0)
    val sessionLogId = "session-$routineId-$safeCompletedAt"

    val exerciseLogs = exercises.mapIndexed { index, item ->
        val record = exerciseRecordsByIndex[index] ?: ExerciseCompletionRecord(
            completedSets = 0,
            completedRepetitionsOrSeconds = 0,
            skipped = true,
        )
        SessionExerciseLog(
            id = "$sessionLogId-ex-$index",
            sessionLogId = sessionLogId,
            exerciseId = item.exerciseId,
            completedSets = record.completedSets,
            completedRepetitionsOrSeconds = record.completedRepetitionsOrSeconds,
            skipped = record.skipped,
        )
    }

    val sessionLog = SessionLog(
        id = sessionLogId,
        routineId = routineId,
        startedAtEpochMilliseconds = startedAtEpochMilliseconds,
        completedAtEpochMilliseconds = safeCompletedAt,
        totalDurationSeconds = totalDurationSeconds,
        completedExercises = exerciseLogs.count { !it.skipped },
        totalExercises = exercises.size,
    )

    return BuiltSessionLogPayload(
        sessionLog = sessionLog,
        exerciseLogs = exerciseLogs,
    )
}
