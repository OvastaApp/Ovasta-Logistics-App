package com.ovasta.logisticsapp.presentation.profile.presentation.components

import com.ovasta.logisticsapp.base.ext.ssp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.components.sharedComposable.formatAmount
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.lgSemiBold
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.earnings_available
import com.ovasta.logisticsapp.shared.resources.ic_price
import com.ovasta.logisticsapp.shared.resources.price_currency
import com.ovasta.logisticsapp.shared.resources.withdraw
import com.ovasta.logisticsapp.shared.resources.withdraw_disabled_suspended
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * An internal courier's withdrawable balance and the Withdraw button on the Wallet screen. Any
 * amount can be withdrawn, even more than the balance; only a suspension turns Withdraw off.
 *
 * @param availableBalance null until loaded
 */
@Composable
fun AvailableBalanceCard(
    availableBalance: Double?,
    isSuspended: Boolean,
    onWithdrawClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canWithdraw = !isSuspended
    // Same compact look as the earnings card on My Work
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.sdp))
            .background(Primary)
            .padding(horizontal = 14.sdp, vertical = 12.sdp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_price),
                        contentDescription = null,
                        tint = Base_white,
                        modifier = Modifier.size(16.sdp)
                    )
                    Spacer(modifier = Modifier.width(6.sdp))
                    Text(
                        text = stringResource(Res.string.earnings_available),
                        style = xsMedium.copy(color = Base_white.copy(alpha = 0.85f)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.sdp))
                // A long amount or a large system font shrinks it rather than cutting it off
                val amountStyle = lgSemiBold.copy(color = Base_white)
                BasicText(
                    text = availableBalance?.let { stringResource(Res.string.price_currency, formatAmount(it)) } ?: "—",
                    style = amountStyle,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 11.ssp, maxFontSize = amountStyle.fontSize)
                )
            }

            Spacer(modifier = Modifier.width(10.sdp))
            Button(
                onClick = onWithdrawClick,
                enabled = canWithdraw,
                shape = RoundedCornerShape(8.sdp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Base_white,
                    contentColor = Primary,
                    disabledContainerColor = Base_white.copy(alpha = 0.35f),
                    disabledContentColor = Base_white
                ),
                contentPadding = PaddingValues(horizontal = 12.sdp, vertical = 6.sdp)
            ) {
                Text(
                    text = stringResource(Res.string.withdraw),
                    style = smSemiBold.copy(color = if (canWithdraw) Primary else Base_white),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isSuspended) {
            Spacer(modifier = Modifier.height(6.sdp))
            Text(
                text = stringResource(Res.string.withdraw_disabled_suspended),
                style = xsMedium.copy(color = Base_white.copy(alpha = 0.9f))
            )
        }
    }
}

@Preview(showBackground = true, locale = "ar")
@Composable
private fun AvailableBalanceCardPreview() {
    AvailableBalanceCard(
        availableBalance = 142.5,
        isSuspended = false,
        onWithdrawClick = {}
    )
}

@Preview(showBackground = true, locale = "ar")
@Composable
private fun SuspendedAvailableBalanceCardPreview() {
    AvailableBalanceCard(
        availableBalance = 142.5,
        isSuspended = true,
        onWithdrawClick = {}
    )
}
