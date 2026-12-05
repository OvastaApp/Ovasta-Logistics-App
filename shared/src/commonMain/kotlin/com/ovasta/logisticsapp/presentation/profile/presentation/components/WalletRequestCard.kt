package com.ovasta.logisticsapp.presentation.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ovasta.logisticsapp.base.Error500
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.StatusCanceled
import com.ovasta.logisticsapp.base.StatusDelivered
import com.ovasta.logisticsapp.base.StatusPending
import com.ovasta.logisticsapp.base.components.sharedComposable.CreatedAtLines
import com.ovasta.logisticsapp.base.components.sharedComposable.formatAmount
import com.ovasta.logisticsapp.base.components.sharedComposable.walletCardSurface
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.lgSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpStatus
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.approved_amount
import com.ovasta.logisticsapp.shared.resources.price_currency
import com.ovasta.logisticsapp.shared.resources.rejection_reason
import org.jetbrains.compose.resources.stringResource

/**
 * A top-up or withdrawal request: the amount and its review status, with the approved amount when
 * the reviewer changed it, or why it was rejected.
 */
@Composable
fun WalletRequestCard(request: TopUpRequest, modifier: Modifier = Modifier) {
    val status = TopUpStatus.fromId(request.status)
    Column(
        modifier = modifier
            .walletCardSurface()
            .padding(12.sdp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The status keeps its width; on a narrow screen the amount wraps instead
            Text(
                text = stringResource(Res.string.price_currency, formatAmount(request.amount ?: 0.0)),
                style = lgSemiBold.copy(color = Primary),
                modifier = Modifier.weight(1f)
            )
            if (status != null) {
                Spacer(modifier = Modifier.width(8.sdp))
                TopUpStatusTag(status = status)
            }
        }

        request.createdAt?.let { createdAt ->
            Spacer(modifier = Modifier.height(4.sdp))
            CreatedAtLines(createdAt = createdAt)
        }

        // The reviewer approved a different amount than requested
        request.adjustedAmount?.takeIf { status != TopUpStatus.REJECTED }?.let { adjustedAmount ->
            Spacer(modifier = Modifier.height(4.sdp))
            Text(
                text = stringResource(
                    Res.string.approved_amount,
                    stringResource(Res.string.price_currency, formatAmount(adjustedAmount))
                ),
                style = xsMedium.copy(color = StatusDelivered)
            )
            request.adjustmentReason?.takeIf { it.isNotBlank() }?.let { reason ->
                Text(text = reason, style = xsMedium.copy(color = Gray600))
            }
        }

        if (status == TopUpStatus.REJECTED) {
            request.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
                Spacer(modifier = Modifier.height(4.sdp))
                Text(
                    text = stringResource(Res.string.rejection_reason, reason),
                    style = xsMedium.copy(color = Error500)
                )
            }
        }
    }
}

@Composable
private fun TopUpStatusTag(status: TopUpStatus) {
    val color = when (status) {
        TopUpStatus.PENDING -> StatusPending
        TopUpStatus.APPROVED -> StatusDelivered
        TopUpStatus.REJECTED -> StatusCanceled
    }
    Text(
        text = stringResource(status.labelRes),
        style = xsMedium.copy(color = color),
        maxLines = 1,
        modifier = Modifier
            .background(
                color.copy(alpha = 0.1f),
                RoundedCornerShape(16.sdp)
            )
            .padding(
                horizontal = 10.sdp,
                vertical = 4.sdp
            )
    )
}
