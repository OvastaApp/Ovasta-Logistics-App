package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import com.ovasta.logisticsapp.base.exception.APIException
import com.ovasta.logisticsapp.data.RemoteConstants
import com.ovasta.logisticsapp.presentation.profile.data.IWalletRepository
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawAmountError
import com.ovasta.logisticsapp.presentation.profile.data.model.validateWithdrawAmount
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

/**
 * The withdraw sheet's steps, shared by the Wallet screen and the My Work tab: the amount (any
 * amount, even more than the available balance), then a confirmation, then `wallet/withdraw`. A
 * refusal from the backend (e.g. suspended) stays in the sheet. After a withdrawal or a refusal
 * [reloadBalance] fetches the new balance, so the sheet and the card show it.
 *
 * @param onWithdrawn after a successful withdrawal, e.g. to say so
 * @param onError any other failure, e.g. offline
 */
class WithdrawFlow(
    private val scope: CoroutineScope,
    private val walletRepository: IWalletRepository,
    private val reloadBalance: () -> Unit,
    private val onWithdrawn: () -> Unit,
    private val onError: (Throwable) -> Unit,
) {
    private val _form = MutableStateFlow<WithdrawFormState?>(null)

    /** The sheet's state while it is open, else null. */
    val form: StateFlow<WithdrawFormState?> = _form.asStateFlow()

    fun open() {
        _form.value = WithdrawFormState()
    }

    fun close() {
        if (_form.value?.isSubmitting == true) return
        _form.value = null
    }

    fun onAmountChange(amountText: String) {
        update { it.copy(amountText = amountText, amountError = null, serverError = null, isConfirming = false) }
    }

    /** Checks the amount; when it can be sent, asks the courier to confirm it. */
    fun review() {
        val form = _form.value ?: return
        val error = validateWithdrawAmount(form.amount)
        update { it.copy(amountError = error, isConfirming = error == null) }
    }

    fun edit() {
        update { it.copy(isConfirming = false) }
    }

    fun confirm() {
        val form = _form.value ?: return
        val amount = form.amount ?: return
        if (form.isSubmitting) return
        update { it.copy(isSubmitting = true, serverError = null) }
        scope.launch {
            kotlin.runCatching {
                walletRepository.withdraw(amount)
            }.onSuccess {
                _form.value = null
                onWithdrawn()
                reloadBalance()
            }.onFailure { error ->
                if (error is APIException && error.code == RemoteConstants.FORBIDDEN_CODE) {
                    update { it.copy(isSubmitting = false, isConfirming = false, serverError = error.errorMessage) }
                    reloadBalance()
                } else {
                    update { it.copy(isSubmitting = false) }
                    onError(error)
                }
            }
        }
    }

    private fun update(transform: (WithdrawFormState) -> WithdrawFormState) {
        _form.update { form -> form?.let(transform) }
    }
}
