package com.jhonnyb.recoveroo.domain.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class ProgressSession(
    val id: String,
    val routineName: String?,
    val completedAtEpochMilliseconds: Long,
    val painScore: Int?,
    val feelingTag: FeelingTag?,
)

data class WeekActivityDay(
    val date: LocalDate,
    val isToday: Boolean,
    val isCompleted: Boolean,
)

data class PainTrendDay(
    val date: LocalDate,
    val averagePainScore: Double?,
)

data class SessionProgress(
    val currentStreakDays: Int,
    val currentWeek: List<WeekActivityDay>,
    val sessionsInLastThirtyDays: Int,
    val painTrend: List<PainTrendDay>,
    val recentSessions: List<ProgressSession>,
) {
    companion object {
        const val PAIN_TREND_DAYS: Int = 14
        const val SESSION_COUNT_DAYS: Int = 30

        /** Calculates progress using history ordered newest first. */
        fun fromHistory(
            sessions: List<ProgressSession>,
            today: LocalDate,
            timeZone: TimeZone,
            recentSessionLimit: Int,
        ): SessionProgress {
            val sessionsByDay = sessions.groupBy { session ->
                Instant.fromEpochMilliseconds(session.completedAtEpochMilliseconds).toLocalDateTime(timeZone).date
            }
            val completedDays = sessionsByDay.keys
            val monday = today.minus(today.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
            val countStart = today.minus(SESSION_COUNT_DAYS - 1, DateTimeUnit.DAY)
            val trendStart = today.minus(PAIN_TREND_DAYS - 1, DateTimeUnit.DAY)

            return SessionProgress(
                currentStreakDays = SessionLog.calculateCurrentStreakDays(
                    completedEpochDays = completedDays.mapTo(mutableSetOf()) { it.toEpochDays() },
                    todayEpochDay = today.toEpochDays(),
                ),
                currentWeek = List(SessionLog.DAYS_IN_WEEK) { offset ->
                    val date = monday.plus(offset, DateTimeUnit.DAY)
                    WeekActivityDay(date = date, isToday = date == today, isCompleted = date in completedDays)
                },
                sessionsInLastThirtyDays = sessionsByDay.entries.sumOf { (date, dailySessions) ->
                    if (date in countStart..today) dailySessions.size else 0
                },
                painTrend = List(PAIN_TREND_DAYS) { offset ->
                    val date = trendStart.plus(offset, DateTimeUnit.DAY)
                    val scores = sessionsByDay[date].orEmpty().mapNotNull { it.painScore }
                    PainTrendDay(date = date, averagePainScore = scores.takeIf { it.isNotEmpty() }?.average())
                },
                recentSessions = sessions.take(recentSessionLimit),
            )
        }
    }
}
