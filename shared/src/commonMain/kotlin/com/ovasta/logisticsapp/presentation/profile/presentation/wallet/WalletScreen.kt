package com.ovasta.logisticsapp.presentation.profile.presentation.wallet

import com.ovasta.logisticsapp.base.ext.ssp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.presentation.profile.presentation.components.WalletRequestCard
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest
import com.ovasta.logisticsapp.shared.resources.wallet_withdrawal_requests
import com.ovasta.logisticsapp.shared.resources.withdrawals_placeholder
import com.ovasta.logisticsapp.shared.resources.Res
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
import com.ovasta.logisticsapp.base.lgSemiBold
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.home.presentation.components.WalletWarningCard
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.SuspensionBanner
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.presentation.components.AvailableBalanceCard
import com.ovasta.logisticsapp.presentation.profile.presentation.components.WithdrawSheetHost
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
            onWithdrawClick = viewModel.withdrawFlow::open,
            onTabSelected = viewModel::selectTab
        )

        WithdrawSheetHost(flow = viewModel.withdrawFlow, availableBalance = viewState.availableBalance)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletContent(
    viewState: WalletViewState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onWithdrawClick: () -> Unit = {},
    onTabSelected: (WalletTab) -> Unit = {}
) {
    val listState = rememberLazyListState()
    val showsRequests = viewState.isInternal && viewState.selectedTab == WalletTab.Requests
    LoadMoreEffect(
        listState = listState,
        itemCount = if (showsRequests) viewState.withdrawals?.size ?: 0 else viewState.transactions?.size ?: 0,
        hasNextPage = if (showsRequests) viewState.withdrawalsHasNextPage else viewState.hasNextPage,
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
            isRefreshing = viewState.isRefreshing,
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
                                isSuspended = viewState.isSuspended,
                                onWithdrawClick = onWithdrawClick
                            )
                        }
                        item(key = "tabs") {
                            WalletTabs(
                                selected = viewState.selectedTab,
                                transactionsCount = viewState.totalCount,
                                requestsCount = viewState.withdrawalsTotalCount,
                                onSelect = onTabSelected
                            )
                        }
                    } else {
                        item(key = "balance") { BalanceCard(balance = viewState.balance) }

                        viewState.walletWarning?.let { warning ->
                            item(key = "wallet_warning") { WalletWarningCard(message = warning) }
                        }

                        item(key = "transactions_header") {
                            ListSectionHeader(
                                title = stringResource(Res.string.wallet_transactions),
                                count = viewState.totalCount
                            )
                        }
                    }

                    if (showsRequests) {
                        withdrawalItems(viewState)
                    } else {
                        transactionItems(transactions, isLoadingMore = viewState.isLoadingMore)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.transactionItems(transactions: List<WalletTransaction>, isLoadingMore: Boolean) {
    if (transactions.isEmpty()) {
        item(key = "empty") {
            EmptyListMessage(message = stringResource(Res.string.wallet_placeholder))
        }
    } else {
        items(transactions) { transaction -> TransactionItem(transaction) }

        if (isLoadingMore) {
            item(key = "loading_more") { LoadingMoreIndicator() }
        }
    }
}

private fun LazyListScope.withdrawalItems(viewState: WalletViewState) {
    val withdrawals = viewState.withdrawals
    when {
        // Not loaded yet: the refresh indicator shows meanwhile
        withdrawals == null -> Unit
        withdrawals.isEmpty() -> item(key = "withdrawals_empty") {
            EmptyListMessage(message = stringResource(Res.string.withdrawals_placeholder))
        }
        else -> {
            items(withdrawals) { request -> WalletRequestCard(request) }

            if (viewState.isLoadingMoreWithdrawals) {
                item(key = "withdrawals_loading_more") { LoadingMoreIndicator() }
            }
        }
    }
}

/** Switches an internal courier's list between transactions and withdrawal requests. */
@Composable
private fun WalletTabs(
    selected: WalletTab,
    transactionsCount: Int,
    requestsCount: Int,
    onSelect: (WalletTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Both tabs as tall as the taller one when a label wraps
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.sdp))
            .background(Base_white)
            .padding(4.sdp)
            .selectableGroup()
    ) {
        WalletTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val (labelRes, count) = when (tab) {
                WalletTab.Transactions -> Res.string.wallet_transactions to transactionsCount
                WalletTab.Requests -> Res.string.wallet_withdrawal_requests to requestsCount
            }
            val label = stringResource(labelRes)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.sdp))
                    .background(if (isSelected) Primary else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(horizontal = 6.sdp, vertical = 8.sdp),
                contentAlignment = Alignment.Center
            ) {
                // On a narrow screen or with a large font the label wraps rather than being cut
                Text(
                    text = if (count > 0) "$label ($count)" else label,
                    style = smSemiBold.copy(color = if (isSelected) Base_white else Gray600),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Double) {
    // Same compact look as the earnings card on My Work
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.sdp))
            .background(Primary)
            .padding(horizontal = 14.sdp, vertical = 12.sdp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(Res.drawable.ic_price),
                contentDescription = null,
                tint = Base_white,
                modifier = Modifier.size(16.sdp)
            )
            Spacer(modifier = Modifier.width(6.sdp))
            Text(
                text = stringResource(Res.string.wallet_balance),
                style = xsMedium.copy(color = Base_white.copy(alpha = 0.85f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(2.sdp))
        // A long amount or a large system font shrinks it rather than cutting it off
        val amountStyle = lgSemiBold.copy(color = Base_white)
        BasicText(
            text = stringResource(Res.string.price_currency, formatAmount(balance)),
            style = amountStyle,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 11.ssp, maxFontSize = amountStyle.fontSize)
        )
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

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun InternalWalletRequestsPreview() {
    WalletContent(
        viewState = WalletViewState(
            isInternal = true,
            availableBalance = 142.5,
            transactions = emptyList(),
            selectedTab = WalletTab.Requests,
            withdrawalsTotalCount = 3,
            withdrawals = listOf(
                WithdrawalRequest(id = 57, amount = 300.0, status = 1, createdAt = "2026-12-06T14:22:10.000000Z"),
                WithdrawalRequest(
                    id = 52, amount = 500.0, adjustedAmount = 450.0, adjustmentReason = "تم خصم رسوم إدارية",
                    status = 2, processedAt = "2026-12-04T09:10:00.000000Z", createdAt = "2026-12-03T18:05:44.000000Z"
                ),
                WithdrawalRequest(
                    id = 48, amount = 200.0, status = 3, rejectionReason = "الرصيد غير كافي",
                    processedAt = "2026-12-01T11:00:00.000000Z", createdAt = "2026-11-30T20:15:32.000000Z"
                ),
            )
        ),
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {}
    )
}
