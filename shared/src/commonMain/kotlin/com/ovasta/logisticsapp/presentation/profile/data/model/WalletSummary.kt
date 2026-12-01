package com.ovasta.logisticsapp.presentation.profile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Response of `wallet`. */
@Serializable
data class WalletSummary(
    // The outsource debit ledger; always 0 for internal couriers
    @SerialName("wallet_balance") val walletBalance: Double? = null,
    // What an internal courier can withdraw; today's earnings join it after midnight (Cairo)
    @SerialName("wallet_available_balance") val availableBalance: Double? = null,
    @SerialName("daily_profit") val dailyProfit: Double? = null,
)

@Serializable
data class WithdrawRequest(
    @SerialName("amount") val amount: Double,
)

/** Why a withdrawal amount can't be sent, checked before the backend would refuse it. */
enum class WithdrawAmountError { Empty, BelowMinimum, AboveAvailable }

const val MIN_WITHDRAW_AMOUNT = 0.01

fun validateWithdrawAmount(amount: Double?, available: Double): WithdrawAmountError? = when {
    amount == null -> WithdrawAmountError.Empty
    amount < MIN_WITHDRAW_AMOUNT -> WithdrawAmountError.BelowMinimum
    amount > available -> WithdrawAmountError.AboveAvailable
    else -> null
}
