package com.jhonnyb.recoveroo.presentation.progress

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import kotlinx.datetime.TimeZone

@Immutable
data class BodyFeelingSummary(
    val goodCount: Int = 0,
    val manageableCount: Int = 0,
    val stiffCount: Int = 0,
) {
    val totalCount: Int
        get() = goodCount + manageableCount + stiffCount
}

@Immutable
sealed interface ProgressState {
    data object Loading : ProgressState
    data object ReadError : ProgressState
    data object Empty : ProgressState
    data class Ready(
        val progress: SessionProgress,
        val timeZone: TimeZone,
        val totalSessionCount: Int = progress.recentSessions.size,
        val bodyFeelingSummary: BodyFeelingSummary = BodyFeelingSummary(),
    ) : ProgressState {
        val remainingSessionCount: Int
            get() = (totalSessionCount - progress.recentSessions.size).coerceAtLeast(0)

        val canShowFewerSessions: Boolean
            get() = progress.recentSessions.size > INITIAL_VISIBLE_SESSION_COUNT
    }

    companion object {
        const val INITIAL_VISIBLE_SESSION_COUNT: Int = 3
        const val SESSION_PAGE_SIZE: Int = 10
    }
}

sealed interface ProgressIntent {
    data object Refresh : ProgressIntent
    data object GoToToday : ProgressIntent
    data object LoadMoreSessions : ProgressIntent
    data object ShowFewerSessions : ProgressIntent
}

sealed interface ProgressEffect {
    data object NavigateToToday : ProgressEffect
}
