package com.ovasta.logisticsapp.presentation.myWork.presentation

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.currentTimeMillis
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatus
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.myWork.data.IMyWorkRepository
import com.ovasta.logisticsapp.presentation.myWork.data.TierChange
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyWorkViewState(
    val status: CourierStatus = CourierStatus(),
    /** Confirmed violations still inside their appeal window, from the first page. */
    val appealableCount: Int = 0,
    /** Violations an admin hasn't decided yet, from the first page. */
    val underReviewCount: Int = 0,
    val isLoading: Boolean = false,
    /** Shown once when the level changed since the courier last looked. */
    val tierChange: TierChange? = null,
)

class MyWorkViewModel(
    private val courierStatusRepository: CourierStatusRepository,
    private val myWorkRepository: IMyWorkRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(MyWorkViewState(status = courierStatusRepository.status.value))
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            courierStatusRepository.status.collect { status ->
                _viewState.update { it.copy(status = status) }
            }
        }
    }

    /** Reloads the balances, the tier and the violations summary together. */
    fun load() {
        if (_viewState.value.isLoading) return
        _viewState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            // Each part shows what it got even when another fails; the first error is reported
            val results = coroutineScope {
                listOf(
                    async { runCatching { courierStatusRepository.refreshHome() } },
                    async { runCatching { courierStatusRepository.refreshTier() } },
                    async { runCatching { loadViolationsSummary() } },
                ).map { it.await() }
            }
            val tierChange = runCatching { courierStatusRepository.takeTierChange() }.getOrNull()
            _viewState.update { it.copy(isLoading = false, tierChange = tierChange ?: it.tierChange) }
            results.firstNotNullOfOrNull { it.exceptionOrNull() }?.let {
                emitComposeUIExceptionEvent(it.toComposeUIException())
            }
        }
    }

    fun dismissTierChange() {
        _viewState.update { it.copy(tierChange = null) }
    }

    private suspend fun loadViolationsSummary() {
        val violations = myWorkRepository.getViolations(page = 1).data.orEmpty()
        val now = currentTimeMillis()
        _viewState.update {
            it.copy(
                appealableCount = violations.count { violation -> violation.canAppeal(now) },
                underReviewCount = violations.count { violation ->
                    violation.violationStatus == ViolationStatus.Pending ||
                        violation.violationStatus == ViolationStatus.Appealed
                }
            )
        }
    }
}
