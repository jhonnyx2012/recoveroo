package com.jhonnyb.recoveroo.fakes

import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSessionLogRepository(
    initialSessions: List<SessionLog> = emptyList(),
    private val routineNames: Map<String, String> = emptyMap(),
    private val shouldFailOnRecord: Boolean = false,
) : SessionLogRepository {

    private val sessionsFlow = MutableStateFlow(initialSessions)
    private val exerciseLogsBySessionId: MutableMap<String, List<SessionExerciseLog>> = mutableMapOf()

    val recordedSessions: List<SessionLog>
        get() = sessionsFlow.value

    fun exerciseLogsForSession(sessionLogId: String): List<SessionExerciseLog> =
        exerciseLogsBySessionId[sessionLogId].orEmpty()

    fun setSessions(sessions: List<SessionLog>) {
        sessionsFlow.value = sessions
    }

    override fun getRecentSessions(limit: Int): Flow<List<SessionLog>> =
        sessionsFlow.map { sessions ->
            sessions.sortedByDescending { it.completedAtEpochMilliseconds }.take(limit)
        }

    override fun getSessionsForRoutine(routineId: String): Flow<List<SessionLog>> =
        sessionsFlow.map { sessions ->
            sessions
                .filter { it.routineId == routineId }
                .sortedByDescending { it.completedAtEpochMilliseconds }
        }

    override fun getSessionsSince(startEpochMilliseconds: Long): Flow<List<SessionLog>> =
        sessionsFlow.map { sessions ->
            sessions
                .filter { it.completedAtEpochMilliseconds >= startEpochMilliseconds }
                .sortedByDescending { it.completedAtEpochMilliseconds }
        }

    override fun getProgressSessions(): Flow<List<ProgressSession>> =
        sessionsFlow.map { sessions ->
            sessions.sortedWith(compareByDescending<SessionLog> { it.completedAtEpochMilliseconds }.thenByDescending { it.id })
                .map { session ->
                    ProgressSession(
                        id = session.id,
                        routineName = routineNames[session.routineId],
                        completedAtEpochMilliseconds = session.completedAtEpochMilliseconds,
                        painScore = session.painScore,
                        feelingTag = session.feelingTag,
                    )
                }
        }

    override suspend fun recordSession(
        sessionLog: SessionLog,
        exerciseLogs: List<SessionExerciseLog>,
    ) {
        if (shouldFailOnRecord) {
            error("Simulated session log write failure")
        }
        sessionsFlow.value = sessionsFlow.value + sessionLog
        exerciseLogsBySessionId[sessionLog.id] = exerciseLogs
    }

    override suspend fun updateCheckIn(
        sessionLogId: String,
        painScore: Int?,
        feelingTag: FeelingTag?,
        notes: String?,
    ) {
        sessionsFlow.value = sessionsFlow.value.map { session ->
            if (session.id == sessionLogId) {
                session.copy(painScore = painScore, feelingTag = feelingTag, notes = notes)
            } else {
                session
            }
        }
    }
}
