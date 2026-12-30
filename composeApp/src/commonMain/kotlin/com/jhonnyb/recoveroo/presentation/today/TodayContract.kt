package com.jhonnyb.recoveroo.presentation.today

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.domain.model.WeekDayStatus

enum class TodayScreenPhase {
    LOADING,
    EMPTY_DAY_ONE,
    ACTIVE_ROUTINES,
    ALL_DONE_TODAY,
}

enum class TimeOfDayGreeting {
    MORNING,
    AFTERNOON,
    EVENING,
    ;

    companion object {
        fun fromLocalHour(hourOfDay: Int): TimeOfDayGreeting = when (hourOfDay) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            else -> EVENING
        }
    }
}

@Immutable
data class DailyPainSlot(
    val dayOfWeekIndex: Int,
    val isToday: Boolean,
    val averagePainScoreTenths: Int?,
)

@Immutable
data class TodayRecoverySnapshot(
    val sessionsLastSevenDays: Int,
    val averagePainScoreTenths: Int?,
    val recentPainScores: List<Int>,
    val dailyPainSlots: List<DailyPainSlot> = emptyList(),
)

@Immutable
data class TodayState(
    val phase: TodayScreenPhase = TodayScreenPhase.LOADING,
    val greeting: TimeOfDayGreeting = TimeOfDayGreeting.MORNING,
    val streakDayCount: Int = 0,
    val remainingSessionsToday: Int = 0,
    val weekDayStatuses: List<WeekDayStatus> = emptyList(),
    val routines: List<RoutineOverview> = emptyList(),
    val recoverySnapshot: TodayRecoverySnapshot? = null,
)

sealed interface TodayIntent {
    data class StartSession(val routineId: String) : TodayIntent
    data object CreateFirstRoutine : TodayIntent
    data object OpenSafetyNotice : TodayIntent
    data object OpenProgress : TodayIntent
    data object RefreshTimeOfDay : TodayIntent
}

sealed interface TodayEffect {
    data class NavigateToGuidedSession(val routineId: String) : TodayEffect
    data object NavigateToCreateRoutine : TodayEffect
    data object OpenSafetyNotice : TodayEffect
    data object NavigateToProgress : TodayEffect
}
