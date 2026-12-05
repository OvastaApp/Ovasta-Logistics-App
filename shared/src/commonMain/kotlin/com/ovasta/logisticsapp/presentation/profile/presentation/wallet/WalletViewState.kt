package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest

/** The internal courier's two wallet lists. */
enum class WalletTab { Transactions, Requests }

data class WalletViewState(
    // Internal couriers see what they can withdraw; outsource agents their debit balance
    val isInternal: Boolean = false,
    // `wallet_balance` from `home` (outsource)
    val balance: Double = 0.0,
    // `wallet_warning` from `home`, shown under the balance; null for none (outsource)
    val walletWarning: String? = null,
    // `wallet_available_balance` from `wallet` (internal)
    val availableBalance: Double = 0.0,
    // A suspended internal courier can't withdraw
    val isSuspended: Boolean = false,
    // Every page loaded so far; null until the first load succeeds
    val transactions: List<WalletTransaction>? = null,
    // Number of transactions across all pages, as reported by the backend
    val totalCount: Int = 0,
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    // Reloading the balance and the first page (initial load / pull to refresh)
    val isLoading: Boolean = false,
    // Appending the next page after scrolling to the end
    val isLoadingMore: Boolean = false,
    // Internal couriers switch between their transactions and their withdrawal requests
    val selectedTab: WalletTab = WalletTab.Transactions,
    // Every page of withdrawal requests loaded so far; null until the Requests tab first loads
    val withdrawals: List<WithdrawalRequest>? = null,
    val withdrawalsTotalCount: Int = 0,
    val withdrawalsPage: Int = 0,
    val withdrawalsHasNextPage: Boolean = false,
    val isLoadingWithdrawals: Boolean = false,
    val isLoadingMoreWithdrawals: Boolean = false,
) {
    /** The pull-to-refresh indicator: the wallet reloading, or the open Requests tab. */
    val isRefreshing: Boolean
        get() = isLoading || (selectedTab == WalletTab.Requests && isLoadingWithdrawals)
}
