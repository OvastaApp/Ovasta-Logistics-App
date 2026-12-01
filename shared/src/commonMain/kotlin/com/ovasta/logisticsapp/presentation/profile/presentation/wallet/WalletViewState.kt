package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawAmountError

data class WalletViewState(
    // Internal couriers see what they can withdraw; outsource agents their debit balance
    val isInternal: Boolean = false,
    // `wallet_balance` from `home` (outsource)
    val balance: Double = 0.0,
    // `wallet_warning` from `home`, shown under the balance; null for none (outsource)
    val walletWarning: String? = null,
    // `wallet_available_balance` from `wallet` (internal)
    val availableBalance: Double = 0.0,
    // Earned today, available after midnight (internal); null when unknown
    val todayEarnings: Double? = null,
    // A suspended internal courier can't withdraw
    val isSuspended: Boolean = false,
    // The withdraw sheet, while open
    val withdraw: WithdrawFormState? = null,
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
)

data class WithdrawFormState(
    val amountText: String = "",
    // Set when the amount was checked and the courier must confirm it
    val isConfirming: Boolean = false,
    val isSubmitting: Boolean = false,
    // The amount can't be sent as is
    val amountError: WithdrawAmountError? = null,
    // The backend refused the withdrawal, e.g. the balance changed meanwhile
    val serverError: String? = null,
) {
    val amount: Double? get() = amountText.toDoubleOrNull()
}
