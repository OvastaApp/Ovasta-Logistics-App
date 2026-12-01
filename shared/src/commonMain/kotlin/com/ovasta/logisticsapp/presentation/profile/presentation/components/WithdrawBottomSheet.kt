package com.ovasta.logisticsapp.presentation.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.Error700
import com.ovasta.logisticsapp.base.Gray500
import com.ovasta.logisticsapp.base.Gray900
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.components.sharedComposable.formatAmount
import com.ovasta.logisticsapp.base.ext.isValidDecimalInput
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.lgMedium
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.profile.data.model.MIN_WITHDRAW_AMOUNT
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawAmountError
import com.ovasta.logisticsapp.presentation.profile.presentation.wallet.WithdrawFormState
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.cancel
import com.ovasta.logisticsapp.shared.resources.edit
import com.ovasta.logisticsapp.shared.resources.price_currency
import com.ovasta.logisticsapp.shared.resources.withdraw
import com.ovasta.logisticsapp.shared.resources.withdraw_all
import com.ovasta.logisticsapp.shared.resources.withdraw_amount
import com.ovasta.logisticsapp.shared.resources.withdraw_available
import com.ovasta.logisticsapp.shared.resources.withdraw_confirm
import com.ovasta.logisticsapp.shared.resources.withdraw_confirm_remaining
import com.ovasta.logisticsapp.shared.resources.withdraw_confirm_title
import com.ovasta.logisticsapp.shared.resources.withdraw_continue
import com.ovasta.logisticsapp.shared.resources.withdraw_error_above
import com.ovasta.logisticsapp.shared.resources.withdraw_error_empty
import com.ovasta.logisticsapp.shared.resources.withdraw_error_minimum
import org.jetbrains.compose.resources.stringResource

/**
 * Withdrawing from the available balance in two steps: the amount (checked against what's
 * available), then a confirmation showing what will be left. The button stays locked while the
 * request is out, so one tap can't withdraw twice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawBottomSheet(
    form: WithdrawFormState,
    availableBalance: Double,
    onAmountChange: (String) -> Unit,
    onWithdrawAll: () -> Unit,
    onContinue: () -> Unit,
    onEdit: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Base_white
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.sdp)
                .padding(bottom = 16.sdp)
        ) {
            val amount = form.amount
            if (form.isConfirming && amount != null) {
                ConfirmStep(
                    amount = amount,
                    remaining = availableBalance - amount,
                    isSubmitting = form.isSubmitting,
                    onEdit = onEdit,
                    onConfirm = onConfirm
                )
            } else {
                AmountStep(
                    form = form,
                    availableBalance = availableBalance,
                    onAmountChange = onAmountChange,
                    onWithdrawAll = onWithdrawAll,
                    onContinue = onContinue,
                    onCancel = onDismiss
                )
            }
        }
    }
}

@Composable
private fun AmountStep(
    form: WithdrawFormState,
    availableBalance: Double,
    onAmountChange: (String) -> Unit,
    onWithdrawAll: () -> Unit,
    onContinue: () -> Unit,
    onCancel: () -> Unit,
) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.withdraw),
        style = lgMedium.copy(color = Gray900),
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(4.sdp))
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(
            Res.string.withdraw_available,
            stringResource(Res.string.price_currency, formatAmount(availableBalance))
        ),
        style = smNormal.copy(color = Gray500),
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(16.sdp))

    val errorText = form.amountError?.let { error -> amountErrorText(error, availableBalance) }
        ?: form.serverError
    OutlinedTextField(
        value = form.amountText,
        textStyle = mdMedium,
        onValueChange = { input ->
            if (isValidDecimalInput(input, maxIntegerDigits = 7, maxDecimals = 2)) onAmountChange(input)
        },
        label = { Text(stringResource(Res.string.withdraw_amount), style = xsMedium) },
        // The currency alone, without an amount
        suffix = { Text(stringResource(Res.string.price_currency, "").trim(), style = xsMedium) },
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it, style = xsMedium.copy(color = Error700)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(4.sdp))
    AssistChip(
        onClick = onWithdrawAll,
        label = { Text(stringResource(Res.string.withdraw_all), style = xsMedium.copy(color = Primary)) }
    )

    Spacer(modifier = Modifier.height(16.sdp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.sdp)
    ) {
        OutlinedButton(
            modifier = Modifier.weight(1f),
            onClick = onCancel,
            shape = RoundedCornerShape(8.sdp),
        ) {
            Text(text = stringResource(Res.string.cancel), style = xsMedium.copy(color = Primary))
        }
        Button(
            modifier = Modifier.weight(1f),
            enabled = form.amountText.isNotBlank(),
            onClick = onContinue,
            shape = RoundedCornerShape(8.sdp),
            colors = primaryButtonColors(),
        ) {
            Text(text = stringResource(Res.string.withdraw_continue), style = xsMedium.copy(color = Base_white))
        }
    }
}

@Composable
private fun ConfirmStep(
    amount: Double,
    remaining: Double,
    isSubmitting: Boolean,
    onEdit: () -> Unit,
    onConfirm: () -> Unit,
) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(
            Res.string.withdraw_confirm_title,
            stringResource(Res.string.price_currency, formatAmount(amount))
        ),
        style = lgMedium.copy(color = Gray900),
        textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.sdp))
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(
            Res.string.withdraw_confirm_remaining,
            stringResource(Res.string.price_currency, formatAmount(remaining.coerceAtLeast(0.0)))
        ),
        style = smNormal.copy(color = Gray500),
        textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(20.sdp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.sdp)
    ) {
        OutlinedButton(
            modifier = Modifier.weight(1f),
            enabled = !isSubmitting,
            onClick = onEdit,
            shape = RoundedCornerShape(8.sdp),
        ) {
            Text(text = stringResource(Res.string.edit), style = xsMedium.copy(color = Primary))
        }
        Button(
            modifier = Modifier.weight(1f),
            enabled = !isSubmitting,
            onClick = onConfirm,
            shape = RoundedCornerShape(8.sdp),
            colors = primaryButtonColors(),
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Base_white,
                    strokeWidth = 2.sdp,
                    modifier = Modifier.size(16.sdp)
                )
            } else {
                Text(text = stringResource(Res.string.withdraw_confirm), style = smMedium.copy(color = Base_white))
            }
        }
    }
}

@Composable
private fun amountErrorText(error: WithdrawAmountError, availableBalance: Double): String = when (error) {
    WithdrawAmountError.Empty -> stringResource(Res.string.withdraw_error_empty)
    WithdrawAmountError.BelowMinimum -> stringResource(
        Res.string.withdraw_error_minimum,
        stringResource(Res.string.price_currency, formatAmount(MIN_WITHDRAW_AMOUNT))
    )
    WithdrawAmountError.AboveAvailable -> stringResource(
        Res.string.withdraw_error_above,
        stringResource(Res.string.price_currency, formatAmount(availableBalance))
    )
}

@Composable
private fun primaryButtonColors() = ButtonDefaults.buttonColors(
    containerColor = Primary,
    contentColor = Base_white,
    disabledContainerColor = Primary.copy(alpha = 0.4f),
    disabledContentColor = Base_white.copy(alpha = 0.7f)
)

@Preview(showBackground = true, locale = "ar")
@Composable
private fun WithdrawBottomSheetPreview() {
    WithdrawBottomSheet(
        form = WithdrawFormState(amountText = "200", amountError = WithdrawAmountError.AboveAvailable),
        availableBalance = 142.5,
        onAmountChange = {},
        onWithdrawAll = {},
        onContinue = {},
        onEdit = {},
        onConfirm = {},
        onDismiss = {}
    )
}
