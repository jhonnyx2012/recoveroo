package com.jhonnyb.recoveroo.domain.model

enum class FeelingTag {
    STIFF,
    MANAGEABLE,
    GOOD,
}

enum class WeekDayStatus {
    COMPLETED,
    MISSED,
    TODAY_READY,
    TODAY_DONE,
    UPCOMING,
}

data class SessionLog(
    val id: String,
    val routineId: String,
    val startedAtEpochMilliseconds: Long,
    val completedAtEpochMilliseconds: Long,
    val totalDurationSeconds: Int,
    val completedExercises: Int,
    val totalExercises: Int,
    val painScore: Int? = null,
    val feelingTag: FeelingTag? = null,
    val notes: String? = null,
) {
    init {
        if (painScore != null) {
            require(painScore in MINIMUM_PAIN_SCORE..MAXIMUM_PAIN_SCORE) {
                "painScore must be between $MINIMUM_PAIN_SCORE and $MAXIMUM_PAIN_SCORE, was $painScore"
            }
        }
        require(totalDurationSeconds >= 0) {
            "totalDurationSeconds must be non-negative, was $totalDurationSeconds"
        }
        require(completedExercises >= 0) {
            "completedExercises must be non-negative, was $completedExercises"
        }
        require(totalExercises >= 0) {
            "totalExercises must be non-negative, was $totalExercises"
        }
    }

    val isHighPainCheckIn: Boolean
        get() = painScore != null && painScore >= HIGH_PAIN_THRESHOLD

    companion object {
        const val MINIMUM_PAIN_SCORE: Int = 1
        const val MAXIMUM_PAIN_SCORE: Int = 5
        const val HIGH_PAIN_THRESHOLD: Int = 4
        const val DAYS_IN_WEEK: Int = 7

        fun calculateCurrentStreakDays(
            completedEpochDays: Set<Long>,
            todayEpochDay: Long,
        ): Int {
            val anchorDay = when {
                todayEpochDay in completedEpochDays -> todayEpochDay
                (todayEpochDay - 1L) in completedEpochDays -> todayEpochDay - 1L
                else -> return 0
            }
            return generateSequence(anchorDay) { day -> day - 1L }
                .takeWhile { day -> day in completedEpochDays }
                .count()
        }

        fun buildCurrentWeekStatuses(
            completedEpochDays: Set<Long>,
            todayEpochDay: Long,
            todayDayOfWeekIndex: Int,
        ): List<WeekDayStatus> {
            val clampedTodayIndex = todayDayOfWeekIndex.coerceIn(0, DAYS_IN_WEEK - 1)
            val mondayEpochDay = todayEpochDay - clampedTodayIndex.toLong()
            return (0 until DAYS_IN_WEEK).map { dayIndex ->
                val dayEpoch = mondayEpochDay + dayIndex.toLong()
                when {
                    dayIndex == clampedTodayIndex && dayEpoch in completedEpochDays -> WeekDayStatus.TODAY_DONE
                    dayIndex == clampedTodayIndex -> WeekDayStatus.TODAY_READY
                    dayIndex > clampedTodayIndex -> WeekDayStatus.UPCOMING
                    dayEpoch in completedEpochDays -> WeekDayStatus.COMPLETED
                    else -> WeekDayStatus.MISSED
                }
            }
        }
    }
}

data class SessionExerciseLog(
    val id: String,
    val sessionLogId: String,
    val exerciseId: String,
    val completedSets: Int,
    val completedRepetitionsOrSeconds: Int,
    val skipped: Boolean,
)
