package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionLogModelsTest {

    @Test
    fun skippedCheckInAllowsNullPainScoreAndFeelingTag() {
        val session = createSessionLog(painScore = null, feelingTag = null)

        assertNull(session.painScore)
        assertNull(session.feelingTag)
        assertFalse(session.isHighPainCheckIn)
    }

    @Test
    fun painScoreBoundaryFlagsHighPainAtFourAndFiveOnly() {
        assertFalse(createSessionLog(painScore = 1).isHighPainCheckIn)
        assertFalse(createSessionLog(painScore = 3).isHighPainCheckIn)
        assertTrue(createSessionLog(painScore = 4).isHighPainCheckIn)
        assertTrue(createSessionLog(painScore = 5).isHighPainCheckIn)
    }

    @Test
    fun outOfRangePainScoreOrNegativeCountsAreRejected() {
        assertFailsWith<IllegalArgumentException> { createSessionLog(painScore = 0) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(painScore = 6) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(totalDurationSeconds = -1) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(completedExercises = -1) }
        assertFailsWith<IllegalArgumentException> { createSessionLog(totalExercises = -1) }
    }

    @Test
    fun streakCalculationHandlesEmptyTodayYesterdayAndBrokenGaps() {
        val today = 20_000L
        assertEquals(0, SessionLog.calculateCurrentStreakDays(emptySet(), today))
        assertEquals(1, SessionLog.calculateCurrentStreakDays(setOf(today), today))
        assertEquals(
            3,
            SessionLog.calculateCurrentStreakDays(setOf(today, today - 1L, today - 2L, today - 4L), today),
        )
        assertEquals(
            2,
            SessionLog.calculateCurrentStreakDays(setOf(today - 1L, today - 2L), today),
        )
        assertEquals(
            0,
            SessionLog.calculateCurrentStreakDays(setOf(today - 2L, today - 3L), today),
        )
    }

    @Test
    fun weeklyConsistencyMarksPastCompletedMissedTodayDoneAndUpcomingDays() {
        val fridayEpochDay = 20_004L
        val statuses = SessionLog.buildCurrentWeekStatuses(
            completedEpochDays = setOf(20_000L, 20_001L, 20_003L, fridayEpochDay),
            todayEpochDay = fridayEpochDay,
            todayDayOfWeekIndex = 4, // Friday (Mon = 0)
        )

        assertEquals(
            listOf(
                WeekDayStatus.COMPLETED, // Mon
                WeekDayStatus.COMPLETED, // Tue
                WeekDayStatus.MISSED, // Wed
                WeekDayStatus.COMPLETED, // Thu
                WeekDayStatus.TODAY_DONE, // Fri
                WeekDayStatus.UPCOMING, // Sat
                WeekDayStatus.UPCOMING, // Sun
            ),
            statuses,
        )

        val readyStatuses = SessionLog.buildCurrentWeekStatuses(
            completedEpochDays = setOf(20_000L, 20_003L),
            todayEpochDay = fridayEpochDay,
            todayDayOfWeekIndex = 4,
        )
        assertEquals(WeekDayStatus.TODAY_READY, readyStatuses[4])
    }

    private fun createSessionLog(
        painScore: Int? = 2,
        feelingTag: FeelingTag? = FeelingTag.MANAGEABLE,
        totalDurationSeconds: Int = 600,
        completedExercises: Int = 4,
        totalExercises: Int = 4,
    ): SessionLog = SessionLog(
        id = "session-1",
        routineId = "routine-1",
        startedAtEpochMilliseconds = 1_000L,
        completedAtEpochMilliseconds = 601_000L,
        totalDurationSeconds = totalDurationSeconds,
        completedExercises = completedExercises,
        totalExercises = totalExercises,
        painScore = painScore,
        feelingTag = feelingTag,
        notes = null,
    )
}
