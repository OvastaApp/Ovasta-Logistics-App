package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.exception.toComposeUIException
import com.ovasta.logisticsapp.base.ext.ToastEvent
import com.ovasta.logisticsapp.presentation.home.data.IHomeServerRemoteDataSource
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.profile.data.IWalletRepository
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

    /** The withdraw sheet (internal couriers only). */
    val withdrawFlow = WithdrawFlow(
        scope = viewModelScope,
        walletRepository = walletRepository,
        reloadBalance = ::loadWallet,
        onWithdrawn = { emitToastEvent(ToastEvent.ResourceToastEvent(Res.string.withdraw_success)) },
        onError = { emitComposeUIExceptionEvent(it.toComposeUIException()) },
    )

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
        // Keeps the Requests tab current too once it has been opened, e.g. after a withdrawal
        _viewState.value.let { if (it.withdrawals != null || it.selectedTab == WalletTab.Requests) loadWithdrawals() }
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
                        _viewState.update { it.copy(availableBalance = wallet.availableBalance ?: 0.0) }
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

    fun selectTab(tab: WalletTab) {
        _viewState.update { it.copy(selectedTab = tab) }
        if (tab == WalletTab.Requests && _viewState.value.withdrawals == null) loadWithdrawals()
    }

    /** Appends the next page of the open tab's list. */
    fun loadNextPage() {
        if (_viewState.value.selectedTab == WalletTab.Requests) loadNextWithdrawalsPage() else loadNextTransactionsPage()
    }

    /** Appends the next page of transactions, if there is one and nothing is loading. */
    private fun loadNextTransactionsPage() {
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

    /** (Re)loads the first page of withdrawal requests, keeping what is on screen until it arrives. */
    private fun loadWithdrawals() {
        if (_viewState.value.isLoadingWithdrawals) return
        _viewState.update { it.copy(isLoadingWithdrawals = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                walletRepository.getWithdrawals(page = FIRST_PAGE)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        withdrawals = page.data.orEmpty(),
                        withdrawalsTotalCount = page.total ?: page.data.orEmpty().size,
                        withdrawalsPage = FIRST_PAGE,
                        withdrawalsHasNextPage = page.hasNextPage,
                        isLoadingWithdrawals = false
                    )
                }
            }.onFailure {
                _viewState.update { state -> state.copy(isLoadingWithdrawals = false) }
                emitComposeUIExceptionEvent(it.toComposeUIException())
            }
        }
    }

    private fun loadNextWithdrawalsPage() {
        val state = _viewState.value
        if (state.isLoadingWithdrawals || state.isLoadingMoreWithdrawals || !state.withdrawalsHasNextPage) return
        val nextPage = state.withdrawalsPage + 1
        _viewState.update { it.copy(isLoadingMoreWithdrawals = true) }
        viewModelScope.launch {
            kotlin.runCatching {
                walletRepository.getWithdrawals(page = nextPage)
            }.onSuccess { page ->
                _viewState.update {
                    it.copy(
                        // A request sent since the first page shifts every page by one
                        withdrawals = (it.withdrawals.orEmpty() + page.data.orEmpty())
                            .distinctBy { request -> request.id },
                        withdrawalsTotalCount = page.total ?: it.withdrawalsTotalCount,
                        withdrawalsPage = nextPage,
                        withdrawalsHasNextPage = page.hasNextPage,
                        isLoadingMoreWithdrawals = false
                    )
                }
            }.onFailure {
                _viewState.update { state -> state.copy(isLoadingMoreWithdrawals = false) }
                emitComposeUIExceptionEvent(it.toComposeUIException())
            }
        }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
