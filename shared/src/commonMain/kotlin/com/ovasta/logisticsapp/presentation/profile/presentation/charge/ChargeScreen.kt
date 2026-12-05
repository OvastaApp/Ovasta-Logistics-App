package com.ovasta.logisticsapp.presentation.profile.presentation.charge

import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.charge
import com.ovasta.logisticsapp.shared.resources.charge_placeholder
import com.ovasta.logisticsapp.shared.resources.ic_add
import com.ovasta.logisticsapp.shared.resources.new_top_up
import com.ovasta.logisticsapp.shared.resources.top_up_requests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray200
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.platform.PickedImage
import com.ovasta.logisticsapp.base.platform.rememberImagePicker
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpStatus
import com.ovasta.logisticsapp.base.components.sharedComposable.EmptyListMessage
import com.ovasta.logisticsapp.base.components.sharedComposable.ListSectionHeader
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadMoreEffect
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadingMoreIndicator
import com.ovasta.logisticsapp.presentation.profile.presentation.components.NewTopUpBottomSheet
import com.ovasta.logisticsapp.presentation.profile.presentation.components.WalletRequestCard
import com.ovasta.logisticsapp.base.ext.sdp

/** Largest top-up proof we upload: under 100 KB (99,999 bytes, so it fits either KB definition). */
private const val MAX_PROOF_IMAGE_BYTES = 99_999

@Composable
fun ChargeScreen(viewModel: ChargeViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current
    // The new top-up form is saveable because the camera / gallery app can push this screen out
    // of memory
    var isTopUpSheetVisible by rememberSaveable { mutableStateOf(false) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var proofImage by rememberSaveable(stateSaver = PickedImage.Saver) { mutableStateOf<PickedImage?>(null) }

    fun closeTopUpSheet() {
        isTopUpSheetVisible = false
        amountText = ""
        proofImage = null
    }

    val imagePicker = rememberImagePicker(maxBytes = MAX_PROOF_IMAGE_BYTES) { proofImage = it }

    // The ViewModel outlives the screen, so refresh on every visit
    LaunchedEffect(Unit) {
        viewModel.loadTopUpRequests()
    }

    LaunchedEffect(viewState.isTopUpSent) {
        if (viewState.isTopUpSent) {
            closeTopUpSheet()
            viewModel.onTopUpSentHandled()
        }
    }

    BaseScreen(viewModel = viewModel) {
        ChargeContent(
            viewState = viewState,
            onBackClick = { navigator.pop() },
            onRefresh = viewModel::loadTopUpRequests,
            onLoadMore = viewModel::loadNextPage,
            onNewTopUpClick = { isTopUpSheetVisible = true }
        )

        if (isTopUpSheetVisible) {
            NewTopUpBottomSheet(
                amountText = amountText,
                onAmountChange = { amountText = it },
                proofImage = proofImage,
                onCameraClick = imagePicker::capturePhoto,
                onGalleryClick = imagePicker::pickFromGallery,
                onRemoveImage = { proofImage = null },
                onSubmit = viewModel::createTopUpRequest,
                onDismiss = { closeTopUpSheet() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChargeContent(
    viewState: ChargeViewState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onNewTopUpClick: () -> Unit
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(
        listState = listState,
        itemCount = viewState.topUpRequests?.size ?: 0,
        hasNextPage = viewState.hasNextPage,
        onLoadMore = onLoadMore
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(
                title = stringResource(Res.string.charge),
                onBackButtonPressed = onBackClick
            )
        },
        bottomBar = { NewTopUpBar(onClick = onNewTopUpClick) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = viewState.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Gray100)
        ) {
            val requests = viewState.topUpRequests
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.sdp),
                verticalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                // Before the first load returns only the refresh indicator shows
                if (requests != null) {
                    item(key = "header") {
                        ListSectionHeader(
                            title = stringResource(Res.string.top_up_requests),
                            count = viewState.totalCount
                        )
                    }

                    if (requests.isEmpty()) {
                        item(key = "empty") {
                            EmptyListMessage(message = stringResource(Res.string.charge_placeholder))
                        }
                    } else {
                        items(requests) { request -> WalletRequestCard(request = request) }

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
private fun NewTopUpBar(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Base_white)
    ) {
        HorizontalDivider(
            thickness = 1.sdp,
            color = Gray200
        )
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.sdp),
            shape = RoundedCornerShape(8.sdp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            contentPadding = PaddingValues(
                vertical = 10.sdp,
                horizontal = 16.sdp
            )
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = null,
                tint = Base_white,
                modifier = Modifier.size(18.sdp)
            )
            Spacer(modifier = Modifier.width(6.sdp))
            Text(
                text = stringResource(Res.string.new_top_up),
                style = mdMedium.copy(color = Base_white)
            )
        }
    }
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun ChargeContentPreview() {
    ChargeContent(
        viewState = ChargeViewState(
            totalCount = 3,
            topUpRequests = listOf(
                TopUpRequest(
                    id = 1,
                    amount = 100.5,
                    status = TopUpStatus.PENDING.id,
                    createdAt = "2026-10-31T10:15:00.000000Z"
                ),
                TopUpRequest(
                    id = 2,
                    amount = 500.0,
                    adjustedAmount = 450.0,
                    adjustmentReason = "Transfer fees deducted",
                    status = TopUpStatus.APPROVED.id,
                    createdAt = "2026-10-28 18:40:00"
                ),
                TopUpRequest(
                    id = 3,
                    amount = 250.0,
                    status = TopUpStatus.REJECTED.id,
                    rejectionReason = "The transfer receipt is not clear",
                    createdAt = "2026-10-25 12:00:00"
                ),
            )
        ),
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {},
        onNewTopUpClick = {}
    )
}
