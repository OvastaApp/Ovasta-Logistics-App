package com.ovasta.logisticsapp.presentation.leave.presentation

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.APIException
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.ToastEvent
import com.ovasta.logisticsapp.data.RemoteConstants
import com.ovasta.logisticsapp.presentation.leave.data.ILeaveRepository
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveReason
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.NewLeaveRequest
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.leave_cancelled
import com.ovasta.logisticsapp.shared.resources.leave_request_sent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class LeaveRequestsViewState(
    // Every page loaded so far; null until the first load succeeds
    val leaves: List<LeaveRequest>? = null,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    // The new-request sheet, while open
    val form: NewLeaveFormState? = null,
    // The request whose cancellation the courier is asked to confirm
    val leaveToCancel: LeaveRequest? = null,
)

data class NewLeaveFormState(
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null,
    val reason: LeaveReason? = null,
    val note: String = "",
    val isSubmitting: Boolean = false,
    // The backend refused the request
    val serverError: String? = null,
) {
    val canSubmit: Boolean
        get() = dateFrom != null && dateTo != null && dateTo >= dateFrom && reason != null && !isSubmitting
}

class LeaveRequestsViewModel(
    private val leaveRepository: ILeaveRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(LeaveRequestsViewState())
    val viewState = _viewState.asStateFlow()

    /** Reloads the first page; later pages are added by [loadNextPage] as the list scrolls. */
    fun load() {
        if (_viewState.value.isLoading) return
        _viewState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                leaveRepository.getLeaveRequests(page = FIRST_PAGE)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        leaves = page.data.orEmpty(),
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
                leaveRepository.getLeaveRequests(page = nextPage)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        leaves = (it.leaves.orEmpty() + page.data.orEmpty()).distinctBy { leave -> leave.id },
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

    fun openNewRequest() {
        _viewState.update { it.copy(form = NewLeaveFormState()) }
    }

    fun closeNewRequest() {
        if (_viewState.value.form?.isSubmitting == true) return
        _viewState.update { it.copy(form = null) }
    }

    fun onDatesSelected(dateFrom: LocalDate, dateTo: LocalDate) {
        updateForm { it.copy(dateFrom = dateFrom, dateTo = dateTo, serverError = null) }
    }

    fun onReasonSelected(reason: LeaveReason) {
        updateForm { it.copy(reason = reason, serverError = null) }
    }

    fun onNoteChange(note: String) {
        updateForm { it.copy(note = note) }
    }

    fun submit() {
        val form = _viewState.value.form ?: return
        if (!form.canSubmit) return
        val request = NewLeaveRequest(
            dateFrom = form.dateFrom.toString(),
            dateTo = form.dateTo.toString(),
            reason = form.reason?.apiValue ?: return,
            note = form.note.trim().ifBlank { null }
        )
        updateForm { it.copy(isSubmitting = true, serverError = null) }
        viewModelScope.launch {
            kotlin.runCatching {
                leaveRepository.createLeaveRequest(request)
            }.onSuccess {
                _viewState.update { it.copy(form = null) }
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.leave_request_sent))
                load()
            }.onFailure { error ->
                // Validation (422) and refusals (403) carry a message worth showing in the sheet
                val code = (error as? APIException)?.code ?: 0
                if (error is APIException && code in 400..499 && code != RemoteConstants.UNAUTHORIZED_CODE) {
                    updateForm { it.copy(isSubmitting = false, serverError = error.errorMessage) }
                } else {
                    updateForm { it.copy(isSubmitting = false) }
                    emitComposeUIExceptionEvent(error.toComposeUIException())
                }
            }
        }
    }

    fun askCancel(leave: LeaveRequest) {
        _viewState.update { it.copy(leaveToCancel = leave) }
    }

    fun dismissCancel() {
        _viewState.update { it.copy(leaveToCancel = null) }
    }

    fun confirmCancel() {
        val leave = _viewState.value.leaveToCancel ?: return
        _viewState.update { it.copy(leaveToCancel = null) }
        viewModelScope.launch {
            setComposeUILoading(true)
            kotlin.runCatching {
                leaveRepository.cancelLeaveRequest(leave.id)
            }.onSuccess {
                setComposeUILoading(false)
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.leave_cancelled))
                load()
            }.onFailure {
                // e.g. "Cannot cancel a leave once it has started"; the list then shows why
                setComposeUILoading(false)
                emitComposeUIExceptionEvent(it.toComposeUIException())
                load()
            }
        }
    }

    private fun updateForm(transform: (NewLeaveFormState) -> NewLeaveFormState) {
        _viewState.update { state -> state.form?.let { state.copy(form = transform(it)) } ?: state }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
