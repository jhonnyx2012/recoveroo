package com.jhonnyb.recoveroo.presentation.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.domain.model.SessionLog
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInState.Status
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PostSessionCheckInViewModel(
    private val sessionLogId: String,
    private val sessionLogRepository: SessionLogRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(PostSessionCheckInState())
    val state: StateFlow<PostSessionCheckInState> = mutableState.asStateFlow()

    private val effectChannel = Channel<PostSessionCheckInEffect>(Channel.BUFFERED)
    val effects: Flow<PostSessionCheckInEffect> = effectChannel.receiveAsFlow()

    fun onIntent(intent: PostSessionCheckInIntent) {
        when (intent) {
            is PostSessionCheckInIntent.SelectPainScore -> {
                if (intent.painScore in SessionLog.MINIMUM_PAIN_SCORE..SessionLog.MAXIMUM_PAIN_SCORE) {
                    mutableState.update { state ->
                        if (state.canEdit) state.copy(painScore = intent.painScore, status = Status.EDITING) else state
                    }
                }
            }

            is PostSessionCheckInIntent.SelectFeeling -> {
                mutableState.update { state ->
                    if (state.canEdit) state.copy(feelingTag = intent.feelingTag, status = Status.EDITING) else state
                }
            }

            PostSessionCheckInIntent.Save -> saveCheckIn()
            PostSessionCheckInIntent.Dismiss -> dismissCheckIn()
        }
    }

    private fun saveCheckIn() {
        val submission = mutableState.getAndUpdate { state ->
            if (state.canSave) state.copy(status = Status.SAVING) else state
        }
        if (!submission.canSave) return

        viewModelScope.launch {
            try {
                sessionLogRepository.updateCheckIn(
                    sessionLogId = sessionLogId,
                    painScore = submission.painScore,
                    feelingTag = submission.feelingTag,
                    notes = null,
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                mutableState.update { it.copy(status = Status.SAVE_FAILED) }
                return@launch
            }

            mutableState.update { it.copy(status = Status.FINISHED) }
            effectChannel.trySend(PostSessionCheckInEffect.NavigateToToday)
        }
    }

    private fun dismissCheckIn() {
        val previousState = mutableState.getAndUpdate { state ->
            if (state.canEdit) state.copy(status = Status.FINISHED) else state
        }
        if (previousState.canEdit) {
            effectChannel.trySend(PostSessionCheckInEffect.NavigateToToday)
        }
    }
}
