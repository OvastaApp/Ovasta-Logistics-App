package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.earnings_available
import com.ovasta.logisticsapp.shared.resources.earnings_today
import com.ovasta.logisticsapp.shared.resources.earnings_today_hint
import com.ovasta.logisticsapp.shared.resources.ic_add
import com.ovasta.logisticsapp.shared.resources.ic_minus
import com.ovasta.logisticsapp.shared.resources.ic_price
import com.ovasta.logisticsapp.shared.resources.price_currency
import com.ovasta.logisticsapp.shared.resources.transaction_earning
import com.ovasta.logisticsapp.shared.resources.transaction_earning_order
import com.ovasta.logisticsapp.shared.resources.transaction_earning_reversal
import com.ovasta.logisticsapp.shared.resources.transaction_earning_reversal_order
import com.ovasta.logisticsapp.shared.resources.transaction_withdrawal
import com.ovasta.logisticsapp.shared.resources.wallet
import com.ovasta.logisticsapp.shared.resources.wallet_balance
import com.ovasta.logisticsapp.shared.resources.wallet_credit
import com.ovasta.logisticsapp.shared.resources.wallet_debit
import com.ovasta.logisticsapp.shared.resources.wallet_placeholder
import com.ovasta.logisticsapp.shared.resources.wallet_transactions
import com.ovasta.logisticsapp.shared.resources.withdraw
import com.ovasta.logisticsapp.shared.resources.withdraw_disabled_suspended
import com.ovasta.logisticsapp.shared.resources.withdraw_nothing_available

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray800
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.StatusCanceled
import com.ovasta.logisticsapp.base.StatusDelivered
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.components.sharedComposable.CreatedAtLines
import com.ovasta.logisticsapp.base.components.sharedComposable.EmptyListMessage
import com.ovasta.logisticsapp.base.components.sharedComposable.ListSectionHeader
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadMoreEffect
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadingMoreIndicator
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.components.sharedComposable.formatAmount
import com.ovasta.logisticsapp.base.components.sharedComposable.walletCardSurface
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xlSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.home.presentation.components.WalletWarningCard
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.SuspensionBanner
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.presentation.components.WithdrawBottomSheet
import com.ovasta.logisticsapp.base.ext.sdp

@Composable
fun WalletScreen(viewModel: WalletViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    // The ViewModel outlives the screen, so refresh on every visit
    LaunchedEffect(Unit) {
        viewModel.loadWallet()
    }

    BaseScreen(viewModel = viewModel) {
        WalletContent(
            viewState = viewState,
            onBackClick = { navigator.pop() },
            onRefresh = viewModel::loadWallet,
            onLoadMore = viewModel::loadNextPage,
            onWithdrawClick = viewModel::openWithdraw
        )

        viewState.withdraw?.let { form ->
            WithdrawBottomSheet(
                form = form,
                availableBalance = viewState.availableBalance,
                onAmountChange = viewModel::onWithdrawAmountChange,
                onWithdrawAll = viewModel::withdrawAll,
                onContinue = viewModel::reviewWithdraw,
                onEdit = viewModel::editWithdraw,
                onConfirm = viewModel::confirmWithdraw,
                onDismiss = viewModel::closeWithdraw
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletContent(
    viewState: WalletViewState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onWithdrawClick: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(
        listState = listState,
        itemCount = viewState.transactions?.size ?: 0,
        hasNextPage = viewState.hasNextPage,
        onLoadMore = onLoadMore
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(
                title = stringResource(Res.string.wallet),
                onBackButtonPressed = onBackClick
            )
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
            val transactions = viewState.transactions
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.sdp),
                verticalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                // Before the first load returns only the refresh indicator shows
                if (transactions != null) {
                    if (viewState.isInternal) {
                        if (viewState.isSuspended) {
                            item(key = "suspension") { SuspensionBanner() }
                        }
                        item(key = "available") {
                            AvailableBalanceCard(
                                availableBalance = viewState.availableBalance,
                                todayEarnings = viewState.todayEarnings,
                                isSuspended = viewState.isSuspended,
                                onWithdrawClick = onWithdrawClick
                            )
                        }
                    } else {
                        item(key = "balance") { BalanceCard(balance = viewState.balance) }

                        viewState.walletWarning?.let { warning ->
                            item(key = "wallet_warning") { WalletWarningCard(message = warning) }
                        }
                    }

                    item(key = "transactions_header") {
                        ListSectionHeader(
                            title = stringResource(Res.string.wallet_transactions),
                            count = viewState.totalCount
                        )
                    }

                    if (transactions.isEmpty()) {
                        item(key = "empty") {
                            EmptyListMessage(message = stringResource(Res.string.wallet_placeholder))
                        }
                    } else {
                        items(transactions) { transaction -> TransactionItem(transaction) }

                        if (viewState.isLoadingMore) {
                            item(key = "loading_more") { LoadingMoreIndicator() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.sdp))
            .background(Primary)
            .padding(16.sdp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_price),
            contentDescription = null,
            tint = Base_white,
            modifier = Modifier.size(28.sdp)
        )
        Spacer(modifier = Modifier.height(8.sdp))
        Text(
            text = stringResource(Res.string.wallet_balance),
            style = smNormal.copy(color = Base_white.copy(alpha = 0.85f))
        )
        Spacer(modifier = Modifier.height(4.sdp))
        Text(
            text = stringResource(Res.string.price_currency, formatAmount(balance)),
            style = xlSemiBold.copy(color = Base_white)
        )
    }
}

/**
 * An internal courier's withdrawable balance, today's earnings (available after midnight) and the
 * Withdraw button, which says why when it can't be used.
 */
@Composable
private fun AvailableBalanceCard(
    availableBalance: Double,
    todayEarnings: Double?,
    isSuspended: Boolean,
    onWithdrawClick: () -> Unit
) {
    val canWithdraw = !isSuspended && availableBalance > 0.0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.sdp))
            .background(Primary)
            .padding(16.sdp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.earnings_available),
            style = smNormal.copy(color = Base_white.copy(alpha = 0.85f))
        )
        Spacer(modifier = Modifier.height(4.sdp))
        Text(
            text = stringResource(Res.string.price_currency, formatAmount(availableBalance)),
            style = xlSemiBold.copy(color = Base_white)
        )

        todayEarnings?.let { today ->
            Spacer(modifier = Modifier.height(10.sdp))
            Text(
                text = stringResource(
                    Res.string.earnings_today,
                    stringResource(Res.string.price_currency, formatAmount(today))
                ),
                style = smMedium.copy(color = Base_white)
            )
            Text(
                text = stringResource(Res.string.earnings_today_hint),
                style = xsMedium.copy(color = Base_white.copy(alpha = 0.8f))
            )
        }

        Spacer(modifier = Modifier.height(14.sdp))
        Button(
            onClick = onWithdrawClick,
            enabled = canWithdraw,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.sdp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Base_white,
                contentColor = Primary,
                disabledContainerColor = Base_white.copy(alpha = 0.35f),
                disabledContentColor = Base_white
            )
        ) {
            Text(
                text = stringResource(Res.string.withdraw),
                style = smSemiBold.copy(color = if (canWithdraw) Primary else Base_white)
            )
        }

        if (!canWithdraw) {
            Spacer(modifier = Modifier.height(6.sdp))
            Text(
                text = stringResource(
                    if (isSuspended) Res.string.withdraw_disabled_suspended
                    else Res.string.withdraw_nothing_available
                ),
                style = xsMedium.copy(color = Base_white.copy(alpha = 0.9f))
            )
        }
    }
}

@Composable
private fun TransactionItem(transaction: WalletTransaction) {
    val isCredit = transaction.isCredit
    val color = if (isCredit) StatusDelivered else StatusCanceled
    val amount = transaction.amount ?: 0.0

    Row(
        modifier = Modifier
            .walletCardSurface()
            .padding(12.sdp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.sdp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(if (isCredit) Res.drawable.ic_add else Res.drawable.ic_minus),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.sdp)
            )
        }

        Spacer(modifier = Modifier.width(10.sdp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description?.takeIf { it.isNotBlank() } ?: transactionLabel(transaction),
                style = smMedium.copy(color = Gray800),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            transaction.createdAt?.let { createdAt ->
                Spacer(modifier = Modifier.height(2.sdp))
                CreatedAtLines(createdAt = createdAt)
            }
        }

        Spacer(modifier = Modifier.width(8.sdp))

        Text(
            text = stringResource(Res.string.price_currency, formatAmount(amount, showPlus = true)),
            style = smSemiBold.copy(color = color)
        )
    }
}

/** A name for a transaction the backend sent without a description. */
@Composable
private fun transactionLabel(transaction: WalletTransaction): String {
    val orderId = transaction.deliveryOrderId
    return when (transaction.type) {
        WalletTransaction.TYPE_EARNING ->
            if (orderId != null) stringResource(Res.string.transaction_earning_order, orderId)
            else stringResource(Res.string.transaction_earning)
        WalletTransaction.TYPE_EARNING_REVERSAL ->
            if (orderId != null) stringResource(Res.string.transaction_earning_reversal_order, orderId)
            else stringResource(Res.string.transaction_earning_reversal)
        WalletTransaction.TYPE_WITHDRAWAL -> stringResource(Res.string.transaction_withdrawal)
        else -> stringResource(if (transaction.isCredit) Res.string.wallet_credit else Res.string.wallet_debit)
    }
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun WalletContentPreview() {
    WalletContent(
        viewState = WalletViewState(
            balance = 180.0,
            walletWarning = "رصيد المحفظة منخفض، يرجى الشحن لاستقبال طلبات جديدة",
            totalCount = 2,
            transactions = listOf(
                    WalletTransaction(
                        id = 1,
                        type = "topup_credit",
                        amount = 100.0,
                        description = "شحن محفظة - طلب #6",
                        createdAt = "2026-10-31T11:47:17.000000Z"
                    ),
                    WalletTransaction(
                        id = 2,
                        type = "delivery_debit",
                        amount = -120.0,
                        description = "استقطاع طلب توصيل #616",
                        deliveryOrderId = 616,
                        createdAt = "2026-10-31T12:13:04.000000Z"
                    ),
                )
        ),
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {}
    )
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun InternalWalletContentPreview() {
    WalletContent(
        viewState = WalletViewState(
            isInternal = true,
            availableBalance = 142.5,
            todayEarnings = 18.2,
            totalCount = 3,
            transactions = listOf(
                WalletTransaction(id = 901, type = "earning", amount = 12.0, deliveryOrderId = 5521, createdAt = "2026-11-29T10:12:00.000000Z"),
                WalletTransaction(id = 900, type = "earning_reversal", amount = -9.0, deliveryOrderId = 5490, createdAt = "2026-11-29T09:00:00.000000Z"),
                WalletTransaction(id = 898, type = "withdrawal", amount = -50.0, createdAt = "2026-11-28T18:40:00.000000Z"),
            )
        ),
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {}
    )
}
