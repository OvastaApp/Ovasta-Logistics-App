package com.ovasta.logisticsapp.presentation.breaks.presentation

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.APIException
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.ToastEvent
import com.ovasta.logisticsapp.base.ext.cairoDateTimeAt
import com.ovasta.logisticsapp.base.ext.cairoEpochMillis
import com.ovasta.logisticsapp.base.ext.currentTimeMillis
import com.ovasta.logisticsapp.data.RemoteConstants
import com.ovasta.logisticsapp.presentation.breaks.data.IBreakRepository
import com.ovasta.logisticsapp.presentation.breaks.data.model.BreakRequest
import com.ovasta.logisticsapp.presentation.breaks.data.model.NewBreakRequest
import com.ovasta.logisticsapp.presentation.breaks.data.model.breakStartAt
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.break_cancelled
import com.ovasta.logisticsapp.shared.resources.break_request_sent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

data class BreakRequestsViewState(
    // Every page loaded so far; null until the first load succeeds
    val breaks: List<BreakRequest>? = null,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    // The new-request sheet, while open
    val form: NewBreakFormState? = null,
    // The request whose cancellation the courier is asked to confirm
    val breakToCancel: BreakRequest? = null,
)

/** The new break: when it starts (Cairo time), for how long, and why. */
data class NewBreakFormState(
    val startDate: LocalDate,
    val startTime: LocalTime,
    val durationMinutes: Int? = null,
    val reason: String = "",
    val isSubmitting: Boolean = false,
    // The start was found to be in the past when sending
    val isStartInPast: Boolean = false,
    // The backend refused the request, e.g. a duration outside the allowed range
    val serverError: String? = null,
) {
    val startMillis: Long get() = LocalDateTime(startDate, startTime).cairoEpochMillis()

    val canSubmit: Boolean get() = durationMinutes != null && !isSubmitting

    companion object {
        /** Starts in about five minutes, on a five-minute mark. */
        fun startingSoon(nowMillis: Long): NewBreakFormState {
            val step = FIVE_MINUTES_MILLIS
            val start = cairoDateTimeAt(((nowMillis + step + step - 1) / step) * step)
            return NewBreakFormState(startDate = start.date, startTime = LocalTime(start.hour, start.minute))
        }
    }
}

private const val FIVE_MINUTES_MILLIS = 5 * 60 * 1000L

// A start this close to now still counts as "now" (the courier took a moment to send it)
private const val START_GRACE_MILLIS = 60 * 1000L

class BreakRequestsViewModel(
    private val breakRepository: IBreakRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(BreakRequestsViewState())
    val viewState = _viewState.asStateFlow()

    /** Reloads the first page; later pages are added by [loadNextPage] as the list scrolls. */
    fun load() {
        if (_viewState.value.isLoading) return
        _viewState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                breakRepository.getBreakRequests(page = FIRST_PAGE)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        breaks = page.data.orEmpty(),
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
                breakRepository.getBreakRequests(page = nextPage)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        breaks = (it.breaks.orEmpty() + page.data.orEmpty()).distinctBy { request -> request.id },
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
        _viewState.update { it.copy(form = NewBreakFormState.startingSoon(currentTimeMillis())) }
    }

    fun closeNewRequest() {
        if (_viewState.value.form?.isSubmitting == true) return
        _viewState.update { it.copy(form = null) }
    }

    fun onStartDateSelected(date: LocalDate) {
        updateForm { it.copy(startDate = date, isStartInPast = false, serverError = null) }
    }

    fun onStartTimeSelected(time: LocalTime) {
        updateForm { it.copy(startTime = time, isStartInPast = false, serverError = null) }
    }

    fun onDurationSelected(minutes: Int) {
        updateForm { it.copy(durationMinutes = minutes, serverError = null) }
    }

    fun onReasonChange(reason: String) {
        updateForm { it.copy(reason = reason) }
    }

    fun submit() {
        val form = _viewState.value.form ?: return
        val duration = form.durationMinutes ?: return
        if (!form.canSubmit) return
        if (form.startMillis < currentTimeMillis() - START_GRACE_MILLIS) {
            updateForm { it.copy(isStartInPast = true) }
            return
        }
        val request = NewBreakRequest(
            startAt = breakStartAt(form.startDate, form.startTime),
            durationMinutes = duration,
            reason = form.reason.trim().ifBlank { null }
        )
        updateForm { it.copy(isSubmitting = true, serverError = null) }
        viewModelScope.launch {
            kotlin.runCatching {
                breakRepository.createBreakRequest(request)
            }.onSuccess {
                _viewState.update { it.copy(form = null) }
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.break_request_sent))
                load()
            }.onFailure { error ->
                // e.g. "Break duration must be between 15 and 120 minutes", said in the sheet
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

    fun askCancel(request: BreakRequest) {
        _viewState.update { it.copy(breakToCancel = request) }
    }

    fun dismissCancel() {
        _viewState.update { it.copy(breakToCancel = null) }
    }

    fun confirmCancel() {
        val request = _viewState.value.breakToCancel ?: return
        _viewState.update { it.copy(breakToCancel = null) }
        viewModelScope.launch {
            setComposeUILoading(true)
            kotlin.runCatching {
                breakRepository.cancelBreakRequest(request.id)
            }.onSuccess {
                setComposeUILoading(false)
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.break_cancelled))
                load()
            }.onFailure {
                // e.g. "Cannot cancel a break once it has started"; the list then shows why
                setComposeUILoading(false)
                emitComposeUIExceptionEvent(it.toComposeUIException())
                load()
            }
        }
    }

    private fun updateForm(transform: (NewBreakFormState) -> NewBreakFormState) {
        _viewState.update { state -> state.form?.let { state.copy(form = transform(it)) } ?: state }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
