package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.APIException
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.ToastEvent
import com.ovasta.logisticsapp.base.ext.formatDecimal
import com.ovasta.logisticsapp.data.RemoteConstants
import com.ovasta.logisticsapp.presentation.home.data.IHomeServerRemoteDataSource
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.profile.data.IWalletRepository
import com.ovasta.logisticsapp.presentation.profile.data.model.validateWithdrawAmount
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.withdraw_success
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WalletViewModel(
    private val walletRepository: IWalletRepository,
    private val homeServerRemoteDataSource: IHomeServerRemoteDataSource,
    private val courierStatusRepository: CourierStatusRepository,
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(WalletViewState())
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            courierStatusRepository.status.collect { status ->
                _viewState.update { it.copy(isSuspended = status.isSuspended) }
            }
        }
    }

    /**
     * (Re)loads the balance and the first page of transactions together, keeping what is on
     * screen until they arrive. Internal couriers' balances come from `wallet`, outsource agents'
     * from `home`. Later pages are added by [loadNextPage].
     */
    fun loadWallet() {
        if (_viewState.value.isLoading) return
        _viewState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val isInternal = courierStatusRepository.loadSavedOutsourceFlag() == false
            _viewState.update { it.copy(isInternal = isInternal) }
            if (isInternal) {
                // Keeps the suspension current; the wallet itself doesn't report it
                launch { runCatching { courierStatusRepository.refreshTier() } }
            }
            kotlin.runCatching {
                coroutineScope {
                    val firstPage = async { walletRepository.getWalletTransactions(page = FIRST_PAGE) }
                    if (isInternal) {
                        val wallet = walletRepository.getWallet()
                        courierStatusRepository.onWalletLoaded(wallet)
                        _viewState.update {
                            it.copy(
                                availableBalance = wallet.availableBalance ?: 0.0,
                                todayEarnings = wallet.dailyProfit
                            )
                        }
                    } else {
                        val home = homeServerRemoteDataSource.getHome().data
                        _viewState.update {
                            it.copy(
                                balance = home?.walletBalance ?: 0.0,
                                walletWarning = home?.walletWarning?.takeIf { warning -> warning.isNotBlank() }
                            )
                        }
                    }
                    firstPage.await()
                }
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        transactions = page.data.orEmpty(),
                        totalCount = page.total ?: page.data.orEmpty().size,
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

    /** Appends the next page of transactions, if there is one and nothing is loading. */
    fun loadNextPage() {
        val state = _viewState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return
        val nextPage = state.currentPage + 1
        _viewState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                walletRepository.getWalletTransactions(page = nextPage)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        // A transaction made since the first page was loaded shifts every page
                        // by one, repeating the previous page's last transaction on this one
                        transactions = (it.transactions.orEmpty() + page.data.orEmpty())
                            .distinctBy { transaction -> transaction.id },
                        totalCount = page.total ?: it.totalCount,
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

    fun openWithdraw() {
        _viewState.update { it.copy(withdraw = WithdrawFormState()) }
    }

    fun closeWithdraw() {
        if (_viewState.value.withdraw?.isSubmitting == true) return
        _viewState.update { it.copy(withdraw = null) }
    }

    fun onWithdrawAmountChange(amountText: String) {
        updateWithdraw { it.copy(amountText = amountText, amountError = null, serverError = null, isConfirming = false) }
    }

    /** Fills in the whole available balance. */
    fun withdrawAll() {
        onWithdrawAmountChange(_viewState.value.availableBalance.formatDecimal(maxDecimals = 2))
    }

    /** Checks the amount; when it can be sent, asks the courier to confirm it. */
    fun reviewWithdraw() {
        val form = _viewState.value.withdraw ?: return
        val error = validateWithdrawAmount(form.amount, _viewState.value.availableBalance)
        updateWithdraw { it.copy(amountError = error, isConfirming = error == null) }
    }

    fun editWithdraw() {
        updateWithdraw { it.copy(isConfirming = false) }
    }

    fun confirmWithdraw() {
        val form = _viewState.value.withdraw ?: return
        val amount = form.amount ?: return
        if (form.isSubmitting) return
        updateWithdraw { it.copy(isSubmitting = true, serverError = null) }
        viewModelScope.launch {
            kotlin.runCatching {
                walletRepository.withdraw(amount)
            }.onSuccess {
                _viewState.update { it.copy(withdraw = null) }
                emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.withdraw_success))
                loadWallet()
            }.onFailure { error ->
                // A refusal (suspended, more than available) is shown in the sheet with the new balance
                if (error is APIException && error.code == RemoteConstants.FORBIDDEN_CODE) {
                    updateWithdraw {
                        it.copy(isSubmitting = false, isConfirming = false, serverError = error.errorMessage)
                    }
                    loadWallet()
                } else {
                    updateWithdraw { it.copy(isSubmitting = false) }
                    emitComposeUIExceptionEvent(error.toComposeUIException())
                }
            }
        }
    }

    private fun updateWithdraw(transform: (WithdrawFormState) -> WithdrawFormState) {
        _viewState.update { state -> state.withdraw?.let { state.copy(withdraw = transform(it)) } ?: state }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
