package com.jhonnyb.recoveroo.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.jhonnyb.recoveroo.data.local.entity.SessionExerciseLogEntity
import com.jhonnyb.recoveroo.data.local.entity.SessionLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionLogDao {

    @Query(
        """
        SELECT * FROM session_logs
        ORDER BY completedAtEpochMilliseconds DESC
        LIMIT :limit
        """,
    )
    fun getRecentSessionsFlow(limit: Int): Flow<List<SessionLogEntity>>

    @Query(
        """
        SELECT * FROM session_logs
        WHERE routineId = :routineId
        ORDER BY completedAtEpochMilliseconds DESC
        """,
    )
    fun getSessionsForRoutineFlow(routineId: String): Flow<List<SessionLogEntity>>

    @Query(
        """
        SELECT * FROM session_logs
        WHERE completedAtEpochMilliseconds >= :startEpochMilliseconds
        ORDER BY completedAtEpochMilliseconds DESC
        """,
    )
    fun getSessionsSinceFlow(startEpochMilliseconds: Long): Flow<List<SessionLogEntity>>

    @Query(
        """
        SELECT session.id, routine.name AS routineName, session.completedAtEpochMilliseconds,
            session.painScore, session.feelingTag
        FROM session_logs AS session
        LEFT JOIN routines AS routine ON routine.id = session.routineId
        ORDER BY session.completedAtEpochMilliseconds DESC, session.id DESC
        """,
    )
    fun getProgressSessionsFlow(): Flow<List<ProgressSessionRow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionLog(sessionLog: SessionLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionExerciseLogs(exerciseLogs: List<SessionExerciseLogEntity>)

    @Transaction
    suspend fun insertSessionWithExercises(
        sessionLog: SessionLogEntity,
        exerciseLogs: List<SessionExerciseLogEntity>,
    ) {
        insertSessionLog(sessionLog)
        if (exerciseLogs.isNotEmpty()) {
            insertSessionExerciseLogs(exerciseLogs)
        }
    }

    @Query(
        """
        UPDATE session_logs
        SET painScore = :painScore, feelingTag = :feelingTag, notes = :notes
        WHERE id = :sessionLogId
        """,
    )
    suspend fun updateCheckIn(
        sessionLogId: String,
        painScore: Int?,
        feelingTag: String?,
        notes: String?,
    ): Int

    @Query("SELECT * FROM session_exercise_logs WHERE sessionLogId = :sessionLogId")
    suspend fun getExerciseLogsForSession(sessionLogId: String): List<SessionExerciseLogEntity>
}

data class ProgressSessionRow(
    val id: String,
    val routineName: String?,
    val completedAtEpochMilliseconds: Long,
    val painScore: Int?,
    val feelingTag: String?,
)
