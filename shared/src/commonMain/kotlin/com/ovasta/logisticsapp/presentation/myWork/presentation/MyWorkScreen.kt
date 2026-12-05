package com.ovasta.logisticsapp.presentation.myWork.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray200
import com.ovasta.logisticsapp.base.Gray500
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.base.Gray800
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.StatusCanceled
import com.ovasta.logisticsapp.base.StatusDelivered
import com.ovasta.logisticsapp.base.StatusPending
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseDialog
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.components.sharedComposable.formatAmount
import com.ovasta.logisticsapp.base.components.sharedComposable.shimmerEffect
import com.ovasta.logisticsapp.base.components.sharedComposable.walletCardSurface
import com.ovasta.logisticsapp.base.ext.formatDecimal
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.ext.toDisplayDay
import com.ovasta.logisticsapp.base.lgSemiBold
import com.ovasta.logisticsapp.base.mdSemiBold
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xlSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatus
import com.ovasta.logisticsapp.presentation.myWork.data.TierChange
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.presentation.myWork.data.model.ProgressCount
import com.ovasta.logisticsapp.presentation.myWork.data.model.TierProgress
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.SuspensionBanner
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.TierSummaryRow
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.rateText
import com.ovasta.logisticsapp.presentation.nav.Violations
import com.ovasta.logisticsapp.presentation.nav.Wallet
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.arrow_narrow_left
import com.ovasta.logisticsapp.shared.resources.dismiss
import com.ovasta.logisticsapp.shared.resources.earnings_available
import com.ovasta.logisticsapp.shared.resources.earnings_open_wallet
import com.ovasta.logisticsapp.shared.resources.ic_price
import com.ovasta.logisticsapp.shared.resources.my_work
import com.ovasta.logisticsapp.shared.resources.ok
import com.ovasta.logisticsapp.shared.resources.price_currency
import com.ovasta.logisticsapp.shared.resources.tier_auto_hint
import com.ovasta.logisticsapp.shared.resources.tier_best_hint
import com.ovasta.logisticsapp.shared.resources.tier_clean_days
import com.ovasta.logisticsapp.shared.resources.tier_down_message
import com.ovasta.logisticsapp.shared.resources.tier_down_title
import com.ovasta.logisticsapp.shared.resources.tier_level
import com.ovasta.logisticsapp.shared.resources.tier_locked
import com.ovasta.logisticsapp.shared.resources.tier_min_rating
import com.ovasta.logisticsapp.shared.resources.tier_next_title
import com.ovasta.logisticsapp.shared.resources.tier_orders
import com.ovasta.logisticsapp.shared.resources.tier_rate_hint
import com.ovasta.logisticsapp.shared.resources.tier_title
import com.ovasta.logisticsapp.shared.resources.tier_top
import com.ovasta.logisticsapp.shared.resources.tier_up_message
import com.ovasta.logisticsapp.shared.resources.tier_up_title
import com.ovasta.logisticsapp.shared.resources.view_violations
import com.ovasta.logisticsapp.shared.resources.violations
import com.ovasta.logisticsapp.shared.resources.violations_appealable_count
import com.ovasta.logisticsapp.shared.resources.violations_none_open
import com.ovasta.logisticsapp.shared.resources.violations_under_review_count
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MyWorkScreen(viewModel: MyWorkViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    // The ViewModel outlives the screen, so refresh on every visit
    LaunchedEffect(Unit) {
        viewModel.load()
    }

    BaseScreen(viewModel = viewModel) {
        MyWorkContent(
            viewState = viewState,
            onRefresh = viewModel::load,
            onWalletClick = { navigator.push(Wallet) },
            onViolationsClick = { navigator.push(Violations) },
        )
    }

    viewState.tierChange?.let { change ->
        TierChangeDialog(
            change = change,
            rate = viewState.status.tier?.takeIf { it.level == change.to }?.rateText(),
            onViewViolations = {
                viewModel.dismissTierChange()
                navigator.push(Violations)
            },
            onDismiss = viewModel::dismissTierChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyWorkContent(
    viewState: MyWorkViewState,
    onRefresh: () -> Unit,
    onWalletClick: () -> Unit,
    onViolationsClick: () -> Unit,
) {
    val status = viewState.status
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(title = stringResource(Res.string.my_work), showBackButton = false)
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = viewState.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Gray100)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.sdp),
                verticalArrangement = Arrangement.spacedBy(10.sdp)
            ) {
                if (status.isSuspended) {
                    item(key = "suspension") { SuspensionBanner() }
                }

                item(key = "earnings") {
                    EarningsCard(availableBalance = status.availableBalance, onWalletClick = onWalletClick)
                }

                item(key = "tier") {
                    val tier = status.tier
                    if (tier?.level != null) TierCard(tier) else CardPlaceholder(height = 180)
                }

                item(key = "violations") {
                    ViolationsRow(
                        appealableCount = viewState.appealableCount,
                        underReviewCount = viewState.underReviewCount,
                        onClick = onViolationsClick
                    )
                }
            }
        }
    }
}

@Composable
private fun TierCard(tier: CourierTier) {
    val level = tier.level ?: return
    Column(
        modifier = Modifier
            .walletCardSurface()
            .padding(16.sdp)
    ) {
        Text(text = stringResource(Res.string.tier_title), style = smMedium.copy(color = Gray500))
        Spacer(modifier = Modifier.height(10.sdp))

        TierSummaryRow(tier = tier, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(12.sdp))
        LevelSteps(level = level)
        Spacer(modifier = Modifier.height(6.sdp))
        Text(
            text = stringResource(Res.string.tier_best_hint, CourierTier.BEST_TIER_LEVEL),
            style = xsMedium
        )

        tier.lockedUntil?.let { lockedUntil ->
            Spacer(modifier = Modifier.height(12.sdp))
            Text(
                text = stringResource(Res.string.tier_locked, lockedUntil.toDisplayDay()),
                style = xsMedium.copy(color = StatusPending),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StatusPending.copy(alpha = 0.1f), RoundedCornerShape(8.sdp))
                    .padding(10.sdp)
            )
        }

        Spacer(modifier = Modifier.height(16.sdp))
        val progress = tier.progress
        val nextLevel = tier.nextLevel
        if (progress == null || nextLevel == null) {
            Text(text = stringResource(Res.string.tier_top), style = smSemiBold.copy(color = StatusDelivered))
        } else {
            Text(
                text = stringResource(Res.string.tier_next_title, nextLevel),
                style = smSemiBold
            )
            progress.cleanDays?.let { count ->
                Spacer(modifier = Modifier.height(10.sdp))
                ProgressRow(label = stringResource(Res.string.tier_clean_days), count = count)
            }
            progress.orders?.let { count ->
                Spacer(modifier = Modifier.height(10.sdp))
                ProgressRow(label = stringResource(Res.string.tier_orders), count = count)
            }
            progress.minRating?.let { rating ->
                Spacer(modifier = Modifier.height(10.sdp))
                Text(
                    text = stringResource(Res.string.tier_min_rating, rating.formatDecimal(maxDecimals = 1)),
                    style = smNormal.copy(color = Gray600)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.sdp))
        Text(text = stringResource(Res.string.tier_auto_hint), style = xsMedium)
    }
}

/**
 * One segment per level, from the worst to the best, filled up to the courier's: level 5 fills
 * one segment, level 1 (the best) all of them.
 */
@Composable
private fun LevelSteps(level: Int) {
    val worst = CourierTier.WORST_TIER_LEVEL
    val filled = (worst - level + 1).coerceIn(0, worst)
    Row(horizontalArrangement = Arrangement.spacedBy(4.sdp)) {
        for (step in 1..worst) {
            // Red at the worst level through green at the best; the levels not reached stay faint
            val color = LEVEL_STEP_COLORS.getOrElse(step - 1) { LEVEL_STEP_COLORS.last() }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.sdp)
                    .clip(RoundedCornerShape(50))
                    .background(if (step <= filled) color else color.copy(alpha = 0.18f))
            )
        }
    }
}

/** One color per stepper segment, from level 5 (worst) to level 1 (best). */
private val LEVEL_STEP_COLORS = listOf(
    StatusCanceled,      // level 5, red
    Color(0xFFF57C00),   // level 4, orange
    StatusPending,       // level 3, amber
    Color(0xFF7CB342),   // level 2, light green
    StatusDelivered,     // level 1, green
)

@Composable
private fun ProgressRow(label: String, count: ProgressCount) {
    val color = if (count.isDone) StatusDelivered else Primary
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, style = smNormal.copy(color = Gray800), modifier = Modifier.weight(1f))
            Text(text = "⁦${count.current} / ${count.required}⁩", style = smSemiBold.copy(color = color))
        }
        Spacer(modifier = Modifier.height(6.sdp))
        LinearProgressIndicator(
            progress = { count.fraction },
            color = color,
            trackColor = Gray200,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(8.sdp)
        )
    }
}

/**
 * The internal courier's withdrawable balance in one row, with the button to the wallet, where
 * they withdraw and see their transactions.
 */
@Composable
private fun EarningsCard(availableBalance: Double?, onWalletClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.sdp))
            .background(Primary)
            .padding(horizontal = 14.sdp, vertical = 12.sdp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.sdp))
            Text(
                text = availableBalance?.let { stringResource(Res.string.price_currency, formatAmount(it)) } ?: "—",
                style = lgSemiBold.copy(color = Base_white),
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(10.sdp))
        Button(
            onClick = onWalletClick,
            shape = RoundedCornerShape(8.sdp),
            colors = ButtonDefaults.buttonColors(containerColor = Base_white, contentColor = Primary),
            contentPadding = PaddingValues(horizontal = 12.sdp, vertical = 6.sdp)
        ) {
            Text(
                text = stringResource(Res.string.earnings_open_wallet),
                style = smSemiBold.copy(color = Primary),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ViolationsRow(appealableCount: Int, underReviewCount: Int, onClick: () -> Unit) {
    val (subtitle, color) = when {
        appealableCount > 0 ->
            stringResource(Res.string.violations_appealable_count, appealableCount) to StatusCanceled
        underReviewCount > 0 ->
            stringResource(Res.string.violations_under_review_count, underReviewCount) to StatusPending
        else -> stringResource(Res.string.violations_none_open) to Gray500
    }
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Base_white),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.sdp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(Res.string.violations), style = mdSemiBold)
                Spacer(modifier = Modifier.height(2.sdp))
                Text(text = subtitle, style = xsMedium.copy(color = color))
            }
            // The back arrow flipped, so it points forward in both LTR and RTL
            Icon(
                painter = painterResource(Res.drawable.arrow_narrow_left),
                contentDescription = null,
                tint = Gray600,
                modifier = Modifier.scale(scaleX = -1f, scaleY = 1f)
            )
        }
    }
}

@Composable
private fun CardPlaceholder(height: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.sdp)
            .clip(RoundedCornerShape(8.sdp))
            .shimmerEffect()
    )
}

@Composable
private fun TierChangeDialog(
    change: TierChange,
    rate: String?,
    onViewViolations: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (change.isPromotion) {
        BaseDialog(
            title = stringResource(Res.string.tier_up_title, change.to),
            message = rate?.let { stringResource(Res.string.tier_up_message, it) },
            primaryButtonText = stringResource(Res.string.ok),
            onPrimaryClick = onDismiss,
            onDismiss = onDismiss
        )
    } else {
        BaseDialog(
            title = stringResource(Res.string.tier_down_title, change.to),
            message = stringResource(Res.string.tier_down_message),
            primaryButtonText = stringResource(Res.string.view_violations),
            secondaryButtonText = stringResource(Res.string.dismiss),
            onPrimaryClick = onViewViolations,
            onSecondaryClick = onDismiss,
            onDismiss = onDismiss
        )
    }
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun MyWorkContentPreview() {
    MyWorkContent(
        viewState = MyWorkViewState(
            status = CourierStatus(
                isOutsource = false,
                availableBalance = 142.5,
                todayEarnings = 18.2,
                tier = CourierTier(
                    level = 3,
                    rate = 78.0,
                    progress = TierProgress(
                        cleanDays = ProgressCount(current = 4, required = 7),
                        orders = ProgressCount(current = 62, required = 100),
                        minRating = 4.5
                    )
                )
            ),
            appealableCount = 1
        ),
        onRefresh = {},
        onWalletClick = {},
        onViolationsClick = {}
    )
}
