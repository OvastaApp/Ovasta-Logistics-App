package com.ovasta.logisticsapp.presentation.myWork.presentation.violations

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.APIException
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.ToastEvent
import com.ovasta.logisticsapp.data.RemoteConstants
import com.ovasta.logisticsapp.presentation.myWork.data.IMyWorkRepository
import com.ovasta.logisticsapp.presentation.myWork.data.model.Violation
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.appeal_sent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ViolationsViewState(
    // Every page loaded so far; null until the first load succeeds
    val violations: List<Violation>? = null,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    // The appeal sheet, while open
    val appeal: AppealFormState? = null,
)

data class AppealFormState(
    val violation: Violation,
    val note: String = "",
    val isSubmitting: Boolean = false,
    // The backend refused the appeal, e.g. its window closed meanwhile
    val serverError: String? = null,
) {
    val canSubmit: Boolean get() = note.trim().length >= MIN_NOTE_LENGTH && !isSubmitting

    companion object {
        const val MIN_NOTE_LENGTH = 5
    }
}

class ViolationsViewModel(
    private val myWorkRepository: IMyWorkRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(ViolationsViewState())
    val viewState = _viewState.asStateFlow()

    fun load() {
        if (_viewState.value.isLoading) return
        _viewState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                myWorkRepository.getViolations(page = FIRST_PAGE)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        violations = page.data.orEmpty(),
                        currentPage = FIRST_PAGE,
                        hasNextPage = page.hasNextPage,
                        isLoading = false
                    )
                }
            }.onFailure {
                _viewState.update { state -> state.copy(isLoading = false) }
                emitComposeUIExceptionEvent(it.toComposeUIException())
            }
        }
    }

    fun loadNextPage() {
        val state = _viewState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return
        val nextPage = state.currentPage + 1
        _viewState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                myWorkRepository.getViolations(page = nextPage)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        violations = (it.violations.orEmpty() + page.data.orEmpty()).distinctBy { violation -> violation.id },
                        currentPage = nextPage,
                        hasNextPage = page.hasNextPage,
                        isLoadingMore = false
                    )
                }
            }.onFailure {
                _viewState.update { state -> state.copy(isLoadingMore = false) }
                emitComposeUIExceptionEvent(it.toComposeUIException())
            }
        }
    }

    fun openAppeal(violation: Violation) {
        _viewState.update { it.copy(appeal = AppealFormState(violation = violation)) }
    }

    fun closeAppeal() {
        if (_viewState.value.appeal?.isSubmitting == true) return
        _viewState.update { it.copy(appeal = null) }
    }

    fun onAppealNoteChange(note: String) {
        updateAppeal { it.copy(note = note, serverError = null) }
    }

    fun submitAppeal() {
        val form = _viewState.value.appeal ?: return
        if (!form.canSubmit) return
        updateAppeal { it.copy(isSubmitting = true, serverError = null) }
        viewModelScope.launch {
            kotlin.runCatching {
                myWorkRepository.appealViolation(form.violation.id, form.note.trim())
            }.onSuccess {
                _viewState.update { it.copy(appeal = null) }
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.appeal_sent))
                load()
            }.onFailure { error ->
                // e.g. "Appeal window has closed": said in the sheet, and the list shows why
                if (error is APIException && error.code == RemoteConstants.FORBIDDEN_CODE) {
                    updateAppeal { it.copy(isSubmitting = false, serverError = error.errorMessage) }
                    load()
                } else {
                    updateAppeal { it.copy(isSubmitting = false) }
                    emitComposeUIExceptionEvent(error.toComposeUIException())
                }
            }
        }
    }

    private fun updateAppeal(transform: (AppealFormState) -> AppealFormState) {
        _viewState.update { state -> state.appeal?.let { state.copy(appeal = transform(it)) } ?: state }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
