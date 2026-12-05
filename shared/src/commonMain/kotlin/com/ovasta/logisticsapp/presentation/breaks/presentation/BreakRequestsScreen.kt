package com.ovasta.logisticsapp.presentation.breaks.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Error700
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray300
import com.ovasta.logisticsapp.base.Gray500
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.base.Gray800
import com.ovasta.logisticsapp.base.Gray900
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.StatusCanceled
import com.ovasta.logisticsapp.base.StatusDelivered
import com.ovasta.logisticsapp.base.StatusPending
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.components.sharedComposable.ConfirmDialog
import com.ovasta.logisticsapp.base.components.sharedComposable.EmptyListMessage
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadMoreEffect
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadingMoreIndicator
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.components.sharedComposable.safeClickable
import com.ovasta.logisticsapp.base.components.sharedComposable.walletCardSurface
import com.ovasta.logisticsapp.base.ext.currentTimeMillis
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.ext.toDisplayDate
import com.ovasta.logisticsapp.base.ext.toDisplayTime
import com.ovasta.logisticsapp.base.ext.todayInCairo
import com.ovasta.logisticsapp.base.lgMedium
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.breaks.data.model.BreakRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveStatus
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.StatusChip
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.break_cancel_title
import com.ovasta.logisticsapp.shared.resources.break_cover_hint
import com.ovasta.logisticsapp.shared.resources.break_duration
import com.ovasta.logisticsapp.shared.resources.break_empty
import com.ovasta.logisticsapp.shared.resources.break_minutes
import com.ovasta.logisticsapp.shared.resources.break_reason
import com.ovasta.logisticsapp.shared.resources.break_request_new
import com.ovasta.logisticsapp.shared.resources.break_requests
import com.ovasta.logisticsapp.shared.resources.break_start
import com.ovasta.logisticsapp.shared.resources.break_start_in_past
import com.ovasta.logisticsapp.shared.resources.break_today
import com.ovasta.logisticsapp.shared.resources.break_tomorrow
import com.ovasta.logisticsapp.shared.resources.cancel
import com.ovasta.logisticsapp.shared.resources.confirm
import com.ovasta.logisticsapp.shared.resources.ic_add
import com.ovasta.logisticsapp.shared.resources.ic_history
import com.ovasta.logisticsapp.shared.resources.leave_cancel
import com.ovasta.logisticsapp.shared.resources.leave_cancel_message
import com.ovasta.logisticsapp.shared.resources.leave_date_range
import com.ovasta.logisticsapp.shared.resources.leave_status_approved
import com.ovasta.logisticsapp.shared.resources.leave_status_cancelled
import com.ovasta.logisticsapp.shared.resources.leave_status_pending
import com.ovasta.logisticsapp.shared.resources.leave_status_rejected
import com.ovasta.logisticsapp.shared.resources.send_request
import com.ovasta.logisticsapp.shared.resources.time_am
import com.ovasta.logisticsapp.shared.resources.time_pm
import kotlinx.coroutines.delay
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Common break lengths offered as chips. The allowed range is admin-configured, so a length
// outside it is refused by the backend with the live bounds, which the sheet shows.
private val BREAK_DURATIONS_MINUTES = listOf(15, 30, 45, 60, 90, 120)

@Composable
fun BreakRequestsScreen(viewModel: BreakRequestsViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    // Updated every minute, so a break that started stops offering Cancel
    val nowMillis by produceState(currentTimeMillis()) {
        while (true) {
            delay(60_000)
            value = currentTimeMillis()
        }
    }

    BaseScreen(viewModel = viewModel) {
        BreakRequestsContent(
            viewState = viewState,
            nowMillis = nowMillis,
            onBackClick = { navigator.pop() },
            onRefresh = viewModel::load,
            onLoadMore = viewModel::loadNextPage,
            onNewRequestClick = viewModel::openNewRequest,
            onCancelClick = viewModel::askCancel
        )

        viewState.form?.let { form ->
            NewBreakBottomSheet(
                form = form,
                onStartDateSelected = viewModel::onStartDateSelected,
                onStartTimeSelected = viewModel::onStartTimeSelected,
                onDurationSelected = viewModel::onDurationSelected,
                onReasonChange = viewModel::onReasonChange,
                onSubmit = viewModel::submit,
                onDismiss = viewModel::closeNewRequest
            )
        }

        viewState.breakToCancel?.let {
            ConfirmDialog(
                title = stringResource(Res.string.break_cancel_title),
                message = stringResource(Res.string.leave_cancel_message),
                onPrimaryClick = viewModel::confirmCancel,
                onDismiss = viewModel::dismissCancel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreakRequestsContent(
    viewState: BreakRequestsViewState,
    nowMillis: Long,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onNewRequestClick: () -> Unit,
    onCancelClick: (BreakRequest) -> Unit,
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(
        listState = listState,
        itemCount = viewState.breaks?.size ?: 0,
        hasNextPage = viewState.hasNextPage,
        onLoadMore = onLoadMore
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(title = stringResource(Res.string.break_requests), onBackButtonPressed = onBackClick)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewRequestClick,
                containerColor = Primary,
                contentColor = Base_white,
                icon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(Res.string.break_request_new), style = smMedium.copy(color = Base_white)) }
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
            val breaks = viewState.breaks
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                // Room under the last item for the floating button
                contentPadding = PaddingValues(start = 12.sdp, end = 12.sdp, top = 12.sdp, bottom = 80.sdp),
                verticalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                if (breaks != null) {
                    if (breaks.isEmpty()) {
                        item(key = "empty") { EmptyListMessage(message = stringResource(Res.string.break_empty)) }
                    } else {
                        items(breaks, key = { it.id }) { request ->
                            BreakItem(
                                request = request,
                                canCancel = request.canCancel(nowMillis),
                                onCancelClick = { onCancelClick(request) }
                            )
                        }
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
private fun BreakItem(request: BreakRequest, canCancel: Boolean, onCancelClick: () -> Unit) {
    val (statusLabel, statusColor) = when (request.breakStatus) {
        LeaveStatus.Pending -> Res.string.leave_status_pending to StatusPending
        LeaveStatus.Approved -> Res.string.leave_status_approved to StatusDelivered
        LeaveStatus.Rejected -> Res.string.leave_status_rejected to StatusCanceled
        LeaveStatus.Cancelled, LeaveStatus.Unknown -> Res.string.leave_status_cancelled to Gray500
    }

    Column(
        modifier = Modifier
            .walletCardSurface()
            .padding(12.sdp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = request.startAt?.toDisplayDate().orEmpty(),
                style = smSemiBold.copy(color = Gray800),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.sdp))
            StatusChip(text = stringResource(statusLabel), color = statusColor)
        }

        Spacer(modifier = Modifier.height(6.sdp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val am = stringResource(Res.string.time_am)
            val pm = stringResource(Res.string.time_pm)
            val start = request.startAt?.toDisplayTime(am, pm)
            val end = request.endAt?.toDisplayTime(am, pm)
            if (start != null) {
                Text(
                    text = if (end != null) stringResource(Res.string.leave_date_range, start, end) else start,
                    style = smMedium.copy(color = Gray800)
                )
                Spacer(modifier = Modifier.width(8.sdp))
            }
            request.durationMinutes?.let { minutes ->
                StatusChip(text = stringResource(Res.string.break_minutes, minutes), color = Primary)
            }
        }

        request.reason?.takeIf { it.isNotBlank() }?.let { reason ->
            Spacer(modifier = Modifier.height(6.sdp))
            Text(text = reason, style = smNormal.copy(color = Gray600))
        }

        if (canCancel) {
            Spacer(modifier = Modifier.height(8.sdp))
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.sdp),
            ) {
                Text(text = stringResource(Res.string.leave_cancel), style = smMedium.copy(color = StatusCanceled))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewBreakBottomSheet(
    form: NewBreakFormState,
    onStartDateSelected: (LocalDate) -> Unit,
    onStartTimeSelected: (LocalTime) -> Unit,
    onDurationSelected: (Int) -> Unit,
    onReasonChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isTimePickerVisible by rememberSaveable { mutableStateOf(false) }
    val today = todayInCairo()
    val tomorrow = today.plus(DatePeriod(days = 1))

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
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.break_request_new),
                style = lgMedium.copy(color = Gray900),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.sdp))
            Text(text = stringResource(Res.string.break_start), style = smMedium.copy(color = Gray800))
            Spacer(modifier = Modifier.height(6.sdp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.sdp)) {
                SelectChip(
                    label = stringResource(Res.string.break_today),
                    selected = form.startDate == today,
                    onClick = { onStartDateSelected(today) }
                )
                SelectChip(
                    label = stringResource(Res.string.break_tomorrow),
                    selected = form.startDate == tomorrow,
                    onClick = { onStartDateSelected(tomorrow) }
                )
            }
            Spacer(modifier = Modifier.height(6.sdp))
            TimeField(time = form.startTime, onClick = { isTimePickerVisible = true })
            if (form.isStartInPast) {
                Spacer(modifier = Modifier.height(4.sdp))
                Text(text = stringResource(Res.string.break_start_in_past), style = xsMedium.copy(color = Error700))
            }

            Spacer(modifier = Modifier.height(16.sdp))
            Text(text = stringResource(Res.string.break_duration), style = smMedium.copy(color = Gray800))
            Spacer(modifier = Modifier.height(6.sdp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.sdp)) {
                BREAK_DURATIONS_MINUTES.forEach { minutes ->
                    SelectChip(
                        label = stringResource(Res.string.break_minutes, minutes),
                        selected = form.durationMinutes == minutes,
                        onClick = { onDurationSelected(minutes) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.sdp))
            // Held here, not read back from the ViewModel: on iOS a keystroke that lands before
            // the StateFlow round-trip resets the input to the older text, the caret ends up in
            // the wrong place and Arabic letters come out of order
            var reason by remember { mutableStateOf(TextFieldValue(form.reason)) }
            OutlinedTextField(
                value = reason,
                onValueChange = {
                    reason = it
                    onReasonChange(it.text)
                },
                textStyle = mdMedium,
                label = { Text(stringResource(Res.string.break_reason), style = xsMedium) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.sdp))
            Text(text = stringResource(Res.string.break_cover_hint), style = xsMedium)

            form.serverError?.let { error ->
                Spacer(modifier = Modifier.height(8.sdp))
                Text(text = error, style = xsMedium.copy(color = Error700))
            }

            Spacer(modifier = Modifier.height(16.sdp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = !form.isSubmitting,
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.sdp),
                ) {
                    Text(text = stringResource(Res.string.cancel), style = xsMedium.copy(color = Primary))
                }
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = form.canSubmit,
                    onClick = onSubmit,
                    shape = RoundedCornerShape(8.sdp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Base_white,
                        disabledContainerColor = Primary.copy(alpha = 0.4f),
                        disabledContentColor = Base_white.copy(alpha = 0.7f)
                    ),
                ) {
                    if (form.isSubmitting) {
                        CircularProgressIndicator(
                            color = Base_white,
                            strokeWidth = 2.sdp,
                            modifier = Modifier.size(16.sdp)
                        )
                    } else {
                        Text(text = stringResource(Res.string.send_request), style = smMedium.copy(color = Base_white))
                    }
                }
            }
        }
    }

    if (isTimePickerVisible) {
        BreakTimePickerDialog(
            initialTime = form.startTime,
            onConfirm = { time ->
                isTimePickerVisible = false
                onStartTimeSelected(time)
            },
            onDismiss = { isTimePickerVisible = false }
        )
    }
}

/** A chip filled with the primary color while selected. */
@Composable
private fun SelectChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = smMedium.copy(color = if (selected) Base_white else Gray800)) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Primary,
            selectedLabelColor = Base_white
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Gray300,
            selectedBorderColor = Primary
        )
    )
}

@Composable
private fun TimeField(time: LocalTime, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.sdp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(width = 1.sdp, color = Gray300, shape = shape)
            .safeClickable(onClick = onClick)
            .padding(12.sdp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_history),
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(20.sdp)
        )
        Spacer(modifier = Modifier.width(10.sdp))
        Text(
            text = time.toDisplayTime(stringResource(Res.string.time_am), stringResource(Res.string.time_pm)),
            style = smMedium.copy(color = Gray800)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BreakTimePickerDialog(
    initialTime: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Base_white,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime(state.hour, state.minute)) }) {
                Text(stringResource(Res.string.confirm), style = smMedium.copy(color = Primary))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel), style = smMedium.copy(color = Gray600))
            }
        },
        text = { TimePicker(state = state) }
    )
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun BreakRequestsContentPreview() {
    BreakRequestsContent(
        viewState = BreakRequestsViewState(
            breaks = listOf(
                BreakRequest(
                    id = 14, startAt = "2026-12-01T15:30:00.000000Z", endAt = "2026-12-01T16:00:00.000000Z",
                    durationMinutes = 30, status = "pending"
                ),
                BreakRequest(
                    id = 12, startAt = "2026-11-30T12:00:00.000000Z", endAt = "2026-11-30T13:00:00.000000Z",
                    durationMinutes = 60, reason = "Prayer and lunch", status = "approved"
                ),
            )
        ),
        nowMillis = 0L,
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {},
        onNewRequestClick = {},
        onCancelClick = {}
    )
}
