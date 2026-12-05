package com.jhonnyb.recoveroo.presentation.checkin

import androidx.compose.runtime.Immutable
import com.jhonnyb.recoveroo.domain.model.FeelingTag
import com.jhonnyb.recoveroo.domain.model.SessionLog

@Immutable
data class PostSessionCheckInState(
    val painScore: Int? = null,
    val feelingTag: FeelingTag? = null,
    val status: Status = Status.EDITING,
) {
    val canEdit: Boolean
        get() = status == Status.EDITING || status == Status.SAVE_FAILED

    val canSave: Boolean
        get() = canEdit && painScore != null

    val isHighPain: Boolean
        get() = painScore != null && painScore >= SessionLog.HIGH_PAIN_THRESHOLD

    enum class Status {
        EDITING,
        SAVING,
        SAVE_FAILED,
        FINISHED,
    }
}

sealed interface PostSessionCheckInIntent {
    data class SelectPainScore(val painScore: Int) : PostSessionCheckInIntent
    data class SelectFeeling(val feelingTag: FeelingTag?) : PostSessionCheckInIntent
    data object Save : PostSessionCheckInIntent
    data object Dismiss : PostSessionCheckInIntent
}

sealed interface PostSessionCheckInEffect {
    data object NavigateToToday : PostSessionCheckInEffect
}
