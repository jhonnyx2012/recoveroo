package com.jhonnyb.recoveroo.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class SessionProgressTest {
    private val toronto = TimeZone.of("America/Toronto")

    @Test
    fun localDatesDefineTheWeekAndBothWindowsAcrossDaylightSaving() {
        val today = LocalDate(2026, 3, 9)
        val sessions = listOf(
            session("late-today", Instant.parse("2026-03-10T03:59:00Z"), 5),
            session("start-of-today", Instant.parse("2026-03-09T04:00:00Z"), 2),
            session("late-yesterday", Instant.parse("2026-03-09T03:59:00Z"), null),
            session("first-trend-day", today.minus(13, DateTimeUnit.DAY).atStartOfDayIn(toronto), 1),
            session("before-trend", today.minus(14, DateTimeUnit.DAY).atStartOfDayIn(toronto), 4),
            session("first-count-day", today.minus(29, DateTimeUnit.DAY).atStartOfDayIn(toronto), 2),
            session("before-count", today.minus(30, DateTimeUnit.DAY).atStartOfDayIn(toronto), 3),
        )

        val progress = SessionProgress.fromHistory(sessions, today, toronto, recentSessionLimit = 3)

        assertEquals(2, progress.currentStreakDays)
        assertEquals(6, progress.sessionsInLastThirtyDays)
        assertEquals(7, progress.currentWeek.size)
        assertEquals(WeekActivityDay(date = today, isToday = true, isCompleted = true), progress.currentWeek.first())
        assertTrue(progress.currentWeek.drop(1).none { it.isToday || it.isCompleted })
        assertEquals(14, progress.painTrend.size)
        assertEquals(PainTrendDay(LocalDate(2026, 2, 24), 1.0), progress.painTrend.first())
        assertNull(progress.painTrend[12].averagePainScore)
        assertEquals(PainTrendDay(today, 3.5), progress.painTrend.last())
        assertEquals(listOf("late-today", "start-of-today", "late-yesterday"), progress.recentSessions.map { it.id })
    }

    @Test
    fun aLongStreakUsesEveryCompletionDayDespiteTheRecentListLimit() {
        val today = LocalDate(2026, 7, 10)
        val sessions = (0 until 40).map { daysAgo ->
            val date = today.minus(daysAgo, DateTimeUnit.DAY)
            session("session-$daysAgo", date.atStartOfDayIn(toronto), null)
        }

        val progress = SessionProgress.fromHistory(sessions, today, toronto, recentSessionLimit = 30)

        assertEquals(40, progress.currentStreakDays)
        assertEquals(30, progress.sessionsInLastThirtyDays)
        assertEquals(30, progress.recentSessions.size)
        assertEquals("session-29", progress.recentSessions.last().id)
        assertTrue(progress.painTrend.all { it.averagePainScore == null })
    }

    @Test
    fun olderHistoryCanFillRecentRowsWithoutCountingAsCurrentActivity() {
        val today = LocalDate(2026, 7, 12)
        val archivedSession = session("older-session", Instant.parse("2026-05-01T04:00:00Z"), null)

        val progress = SessionProgress.fromHistory(listOf(archivedSession), today, toronto, recentSessionLimit = 30)

        assertEquals(0, progress.currentStreakDays)
        assertEquals(0, progress.sessionsInLastThirtyDays)
        assertEquals(listOf(archivedSession), progress.recentSessions)
        assertTrue(progress.currentWeek.last().isToday)
        assertFalse(progress.currentWeek.last().isCompleted)
        assertTrue(progress.painTrend.all { it.averagePainScore == null })
    }

    private fun session(id: String, completedAt: Instant, painScore: Int?) = ProgressSession(
        id = id,
        routineName = "Recovery routine",
        completedAtEpochMilliseconds = completedAt.toEpochMilliseconds(),
        painScore = painScore,
        feelingTag = null,
    )
}
