package com.ovasta.logisticsapp.presentation.myWork.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.Error300
import com.ovasta.logisticsapp.base.Error50
import com.ovasta.logisticsapp.base.Error600
import com.ovasta.logisticsapp.base.Error700
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.ext.formatDecimal
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.lgSemiBold
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xlSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.ic_info
import com.ovasta.logisticsapp.shared.resources.suspension_message
import com.ovasta.logisticsapp.shared.resources.suspension_title
import com.ovasta.logisticsapp.shared.resources.tier_level
import com.ovasta.logisticsapp.shared.resources.tier_of_max
import com.ovasta.logisticsapp.shared.resources.tier_rate_hint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Shown while an internal courier is suspended. The backend only blocks withdrawals for now, so
 * this informs; it doesn't stop them going online.
 */
@Composable
fun SuspensionBanner(modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(8.sdp),
        colors = CardDefaults.cardColors(containerColor = Error50),
        border = BorderStroke(width = 1.sdp, color = Error300),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.sdp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_info),
                contentDescription = null,
                tint = Error600,
                modifier = Modifier.size(22.sdp)
            )
            Spacer(modifier = Modifier.width(10.sdp))
            Column {
                Text(
                    text = stringResource(Res.string.suspension_title),
                    style = smSemiBold.copy(color = Error700)
                )
                Spacer(modifier = Modifier.height(2.sdp))
                Text(
                    text = stringResource(Res.string.suspension_message),
                    style = xsMedium.copy(color = Error700)
                )
            }
        }
    }
}

/** The tier's rate as "78" or "78.5", without trailing zeros. */
fun CourierTier.rateText(): String = (rate ?: 0.0).formatDecimal(maxDecimals = 1)

/** The level in a circle with "Level 3 / out of 5 levels", and the pay rate ("78% of each delivery fee"). */
@Composable
fun TierSummaryRow(tier: CourierTier, modifier: Modifier = Modifier) {
    val level = tier.level ?: return
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.sdp)
                .clip(CircleShape)
                .background(Primary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = level.toString(), style = xlSemiBold.copy(color = Base_white))
        }
        Spacer(modifier = Modifier.width(12.sdp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(Res.string.tier_level, level), style = lgSemiBold)
            Text(text = stringResource(Res.string.tier_of_max, CourierTier.MAX_TIER_LEVEL), style = xsMedium)
        }
        if (tier.rate != null) {
            Column(horizontalAlignment = Alignment.End) {
                // Kept left-to-right so the % stays after the number in Arabic
                Text(text = "⁦${tier.rateText()}%⁩", style = xlSemiBold.copy(color = Primary))
                Text(text = stringResource(Res.string.tier_rate_hint), style = xsMedium)
            }
        }
    }
}

/** Home's card with the courier's level and pay rate; opens My Work on tap. */
@Composable
fun TierSummaryCard(tier: CourierTier, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Base_white),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        TierSummaryRow(
            tier = tier,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.sdp)
        )
    }
}

/** A colored status label, e.g. "Under review". */
@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Text(
        text = text,
        style = xsMedium.copy(color = color),
        maxLines = 1,
        modifier = modifier
            .background(color.copy(alpha = 0.12f), shape)
            .padding(horizontal = 8.sdp, vertical = 3.sdp)
    )
}

@Preview(showBackground = true, locale = "ar")
@Composable
private fun SuspensionBannerPreview() {
    SuspensionBanner()
}

@Preview(showBackground = true, locale = "ar")
@Composable
private fun TierSummaryCardPreview() {
    TierSummaryCard(tier = CourierTier(level = 3, rate = 78.0), onClick = {})
}
