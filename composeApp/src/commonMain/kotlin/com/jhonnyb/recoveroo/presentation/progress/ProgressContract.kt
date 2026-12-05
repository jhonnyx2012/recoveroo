package com.jhonnyb.recoveroo.presentation.progress

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.SessionProgress
import kotlinx.datetime.TimeZone

@Immutable
sealed interface ProgressState {
    data object Loading : ProgressState
    data object ReadError : ProgressState
    data object Empty : ProgressState
    data class Ready(val progress: SessionProgress, val timeZone: TimeZone) : ProgressState
}

sealed interface ProgressIntent {
    data object Refresh : ProgressIntent
    data object GoToToday : ProgressIntent
}

sealed interface ProgressEffect {
    data object NavigateToToday : ProgressEffect
}
