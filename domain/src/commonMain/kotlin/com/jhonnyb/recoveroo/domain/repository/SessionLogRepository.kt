package com.jhonnyb.recoveroo.domain.repository

import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog
import kotlinx.coroutines.flow.Flow

interface SessionLogRepository {
    fun getRecentSessions(limit: Int = DEFAULT_RECENT_SESSION_LIMIT): Flow<List<SessionLog>>

    fun getSessionsForRoutine(routineId: String): Flow<List<SessionLog>>

    fun getSessionsSince(startEpochMilliseconds: Long): Flow<List<SessionLog>>

    /** Observes completed sessions and their feedback in newest-first order. */
    fun getProgressSessions(): Flow<List<ProgressSession>>


    suspend fun recordSession(
        sessionLog: SessionLog,
        exerciseLogs: List<SessionExerciseLog>,
    )

    /** Updates the check-in on an existing session. Throws if that session is missing. */
    suspend fun updateCheckIn(
        sessionLogId: String,
        painScore: Int?,
        feelingTag: FeelingTag?,
        notes: String?,
    )

    companion object {
        const val DEFAULT_RECENT_SESSION_LIMIT: Int = 30
    }
}
