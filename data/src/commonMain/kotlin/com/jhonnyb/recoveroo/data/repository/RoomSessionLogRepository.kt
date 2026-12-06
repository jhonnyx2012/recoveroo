package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.dao.SessionLogDao
import com.jhonnyb.recoveroo.data.mapper.toDomain
import com.jhonnyb.recoveroo.data.mapper.toEntity
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.ProgressSession
import com.jhonnyb.recoveroo.domain.model.SessionExerciseLog
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class RoomSessionLogRepository(
    private val sessionLogDao: SessionLogDao,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : SessionLogRepository {

    override fun getRecentSessions(limit: Int): Flow<List<SessionLog>> =
        sessionLogDao.getRecentSessionsFlow(limit)
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(backgroundDispatcher)

    override fun getSessionsForRoutine(routineId: String): Flow<List<SessionLog>> =
        sessionLogDao.getSessionsForRoutineFlow(routineId)
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(backgroundDispatcher)

    override fun getSessionsSince(startEpochMilliseconds: Long): Flow<List<SessionLog>> =
        sessionLogDao.getSessionsSinceFlow(startEpochMilliseconds)
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(backgroundDispatcher)

    override fun getProgressSessions(): Flow<List<ProgressSession>> =
        sessionLogDao.getProgressSessionsFlow()
            .map { rows -> rows.map { it.toDomain() } }
            .distinctUntilChanged()
            .flowOn(backgroundDispatcher)

    override suspend fun recordSession(
        sessionLog: SessionLog,
        exerciseLogs: List<SessionExerciseLog>,
    ) {
        sessionLogDao.insertSessionWithExercises(
            sessionLog = sessionLog.toEntity(),
            exerciseLogs = exerciseLogs.map { it.copy(sessionLogId = sessionLog.id).toEntity() },
        )
    }

    override suspend fun updateCheckIn(
        sessionLogId: String,
        painScore: Int?,
        feelingTag: FeelingTag?,
        notes: String?,
    ) {
        if (painScore != null) {
            require(painScore in SessionLog.MINIMUM_PAIN_SCORE..SessionLog.MAXIMUM_PAIN_SCORE) {
                "painScore must be between ${SessionLog.MINIMUM_PAIN_SCORE} and ${SessionLog.MAXIMUM_PAIN_SCORE}, was $painScore"
            }
        }
        val updatedRows = sessionLogDao.updateCheckIn(
            sessionLogId = sessionLogId,
            painScore = painScore,
            feelingTag = feelingTag?.name,
            notes = notes,
        )
        check(updatedRows == 1) { "Session log was not found: $sessionLogId" }
    }
}
