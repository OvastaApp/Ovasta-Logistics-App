package com.ovasta.logisticsapp.presentation.leave.presentation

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.ovasta.logisticsapp.base.ext.todayInCairo
import com.ovasta.logisticsapp.base.lgMedium
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveReason
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveStatus
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveType
import com.ovasta.logisticsapp.presentation.leave.data.model.expectedLeaveType
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.StatusChip
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.cancel
import com.ovasta.logisticsapp.shared.resources.confirm
import com.ovasta.logisticsapp.shared.resources.ic_add
import com.ovasta.logisticsapp.shared.resources.ic_calendar
import com.ovasta.logisticsapp.shared.resources.leave_auto_approved
import com.ovasta.logisticsapp.shared.resources.leave_cancel
import com.ovasta.logisticsapp.shared.resources.leave_cancel_message
import com.ovasta.logisticsapp.shared.resources.leave_cancel_title
import com.ovasta.logisticsapp.shared.resources.leave_choose_dates
import com.ovasta.logisticsapp.shared.resources.leave_date_range
import com.ovasta.logisticsapp.shared.resources.leave_dates
import com.ovasta.logisticsapp.shared.resources.leave_empty
import com.ovasta.logisticsapp.shared.resources.leave_expected_emergency
import com.ovasta.logisticsapp.shared.resources.leave_expected_planned
import com.ovasta.logisticsapp.shared.resources.leave_note
import com.ovasta.logisticsapp.shared.resources.leave_over_quota
import com.ovasta.logisticsapp.shared.resources.leave_reason
import com.ovasta.logisticsapp.shared.resources.leave_reason_family
import com.ovasta.logisticsapp.shared.resources.leave_reason_other
import com.ovasta.logisticsapp.shared.resources.leave_reason_personal
import com.ovasta.logisticsapp.shared.resources.leave_reason_sick
import com.ovasta.logisticsapp.shared.resources.leave_request_new
import com.ovasta.logisticsapp.shared.resources.leave_requests
import com.ovasta.logisticsapp.shared.resources.leave_status_approved
import com.ovasta.logisticsapp.shared.resources.leave_status_cancelled
import com.ovasta.logisticsapp.shared.resources.leave_status_pending
import com.ovasta.logisticsapp.shared.resources.leave_status_rejected
import com.ovasta.logisticsapp.shared.resources.leave_type_emergency
import com.ovasta.logisticsapp.shared.resources.leave_type_planned
import com.ovasta.logisticsapp.shared.resources.send_request
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Composable
fun LeaveRequestsScreen(viewModel: LeaveRequestsViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    BaseScreen(viewModel = viewModel) {
        LeaveRequestsContent(
            viewState = viewState,
            today = todayInCairo(),
            onBackClick = { navigator.pop() },
            onRefresh = viewModel::load,
            onLoadMore = viewModel::loadNextPage,
            onNewRequestClick = viewModel::openNewRequest,
            onCancelClick = viewModel::askCancel
        )

        viewState.form?.let { form ->
            NewLeaveBottomSheet(
                form = form,
                onDatesSelected = viewModel::onDatesSelected,
                onReasonSelected = viewModel::onReasonSelected,
                onNoteChange = viewModel::onNoteChange,
                onSubmit = viewModel::submit,
                onDismiss = viewModel::closeNewRequest
            )
        }

        viewState.leaveToCancel?.let {
            ConfirmDialog(
                title = stringResource(Res.string.leave_cancel_title),
                message = stringResource(Res.string.leave_cancel_message),
                onPrimaryClick = viewModel::confirmCancel,
                onDismiss = viewModel::dismissCancel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveRequestsContent(
    viewState: LeaveRequestsViewState,
    today: LocalDate,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onNewRequestClick: () -> Unit,
    onCancelClick: (LeaveRequest) -> Unit,
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(
        listState = listState,
        itemCount = viewState.leaves?.size ?: 0,
        hasNextPage = viewState.hasNextPage,
        onLoadMore = onLoadMore
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(title = stringResource(Res.string.leave_requests), onBackButtonPressed = onBackClick)
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewRequestClick,
                containerColor = Primary,
                contentColor = Base_white,
                icon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(Res.string.leave_request_new), style = smMedium.copy(color = Base_white)) }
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
            val leaves = viewState.leaves
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                // Room under the last item for the floating button
                contentPadding = PaddingValues(start = 12.sdp, end = 12.sdp, top = 12.sdp, bottom = 80.sdp),
                verticalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                if (leaves != null) {
                    if (leaves.isEmpty()) {
                        item(key = "empty") { EmptyListMessage(message = stringResource(Res.string.leave_empty)) }
                    } else {
                        items(leaves, key = { it.id }) { leave ->
                            LeaveItem(
                                leave = leave,
                                canCancel = leave.canCancel(today),
                                onCancelClick = { onCancelClick(leave) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeaveItem(leave: LeaveRequest, canCancel: Boolean, onCancelClick: () -> Unit) {
    val (statusLabel, statusColor) = when (leave.leaveStatus) {
        LeaveStatus.Pending -> Res.string.leave_status_pending to StatusPending
        LeaveStatus.Approved ->
            (if (leave.isAutoApproved) Res.string.leave_auto_approved else Res.string.leave_status_approved) to StatusDelivered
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
                text = dateRangeText(leave),
                style = smSemiBold.copy(color = Gray800),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.sdp))
            StatusChip(text = stringResource(statusLabel), color = statusColor)
        }

        Spacer(modifier = Modifier.height(6.sdp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.sdp)) {
            LeaveReason.fromApi(leave.reason)?.let { reason ->
                StatusChip(text = stringResource(reason.label()), color = Gray600)
            }
            leave.leaveType?.let { type ->
                StatusChip(
                    text = stringResource(
                        if (type == LeaveType.Planned) Res.string.leave_type_planned else Res.string.leave_type_emergency
                    ),
                    color = if (type == LeaveType.Planned) Primary else StatusPending
                )
            }
        }

        leave.note?.takeIf { it.isNotBlank() }?.let { note ->
            Spacer(modifier = Modifier.height(6.sdp))
            Text(text = note, style = smNormal.copy(color = Gray600))
        }

        if (leave.isOverQuota && leave.leaveStatus == LeaveStatus.Pending) {
            Spacer(modifier = Modifier.height(6.sdp))
            Text(text = stringResource(Res.string.leave_over_quota), style = xsMedium.copy(color = StatusPending))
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

@Composable
private fun dateRangeText(leave: LeaveRequest): String {
    // Unreadable dates are shown as sent
    val from = leave.startDate?.toDisplayDate() ?: leave.dateFrom.orEmpty()
    val to = leave.endDate?.toDisplayDate() ?: leave.dateTo
    return if (to == null || to == from) from else stringResource(Res.string.leave_date_range, from, to)
}

private fun LeaveReason.label(): StringResource = when (this) {
    LeaveReason.Sick -> Res.string.leave_reason_sick
    LeaveReason.Personal -> Res.string.leave_reason_personal
    LeaveReason.Family -> Res.string.leave_reason_family
    LeaveReason.Other -> Res.string.leave_reason_other
}

/** The leave reasons as chips; the selected one is filled with the primary color. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReasonPicker(selected: LeaveReason?, onReasonSelected: (LeaveReason) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.sdp)) {
        LeaveReason.entries.forEach { reason ->
            val isSelected = selected == reason
            FilterChip(
                selected = isSelected,
                onClick = { onReasonSelected(reason) },
                label = {
                    Text(
                        stringResource(reason.label()),
                        style = smMedium.copy(color = if (isSelected) Base_white else Gray800)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Primary,
                    selectedLabelColor = Base_white
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Gray300,
                    selectedBorderColor = Primary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewLeaveBottomSheet(
    form: NewLeaveFormState,
    onDatesSelected: (LocalDate, LocalDate) -> Unit,
    onReasonSelected: (LeaveReason) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isDatePickerVisible by rememberSaveable { mutableStateOf(false) }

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
                text = stringResource(Res.string.leave_request_new),
                style = lgMedium.copy(color = Gray900),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.sdp))
            Text(text = stringResource(Res.string.leave_dates), style = smMedium.copy(color = Gray800))
            Spacer(modifier = Modifier.height(6.sdp))
            DatesField(
                dateFrom = form.dateFrom,
                dateTo = form.dateTo,
                onClick = { isDatePickerVisible = true }
            )

            form.dateFrom?.let { dateFrom ->
                // Recomputed as the courier picks; the backend makes the final call
                val type = remember(dateFrom) { expectedLeaveType(dateFrom, currentTimeMillis()) }
                Spacer(modifier = Modifier.height(6.sdp))
                Text(
                    text = stringResource(
                        if (type == LeaveType.Planned) Res.string.leave_expected_planned
                        else Res.string.leave_expected_emergency
                    ),
                    style = xsMedium.copy(color = if (type == LeaveType.Planned) Primary else StatusPending)
                )
            }

            Spacer(modifier = Modifier.height(16.sdp))
            Text(text = stringResource(Res.string.leave_reason), style = smMedium.copy(color = Gray800))
            Spacer(modifier = Modifier.height(6.sdp))
            ReasonPicker(selected = form.reason, onReasonSelected = onReasonSelected)

            Spacer(modifier = Modifier.height(12.sdp))
            // Held here, not read back from the ViewModel: on iOS a keystroke that lands before
            // the StateFlow round-trip resets the input to the older text, the caret ends up in
            // the wrong place and Arabic letters come out of order
            var note by remember { mutableStateOf(TextFieldValue(form.note)) }
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    onNoteChange(it.text)
                },
                textStyle = mdMedium,
                label = { Text(stringResource(Res.string.leave_note), style = xsMedium) },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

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

    if (isDatePickerVisible) {
        LeaveDateRangePickerDialog(
            initialFrom = form.dateFrom,
            initialTo = form.dateTo,
            onConfirm = { from, to ->
                isDatePickerVisible = false
                onDatesSelected(from, to)
            },
            onDismiss = { isDatePickerVisible = false }
        )
    }
}

@Composable
private fun DatesField(dateFrom: LocalDate?, dateTo: LocalDate?, onClick: () -> Unit) {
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
            painter = painterResource(Res.drawable.ic_calendar),
            contentDescription = null,
            tint = Primary,
            modifier = Modifier.size(20.sdp)
        )
        Spacer(modifier = Modifier.width(10.sdp))
        val text = when {
            dateFrom == null -> stringResource(Res.string.leave_choose_dates)
            dateTo == null || dateTo == dateFrom -> dateFrom.toDisplayDate()
            else -> stringResource(Res.string.leave_date_range, dateFrom.toDisplayDate(), dateTo.toDisplayDate())
        }
        Text(text = text, style = smMedium.copy(color = if (dateFrom == null) Gray500 else Gray800))
    }
}

/**
 * Picks the leave's first and last day; one tap on the same day twice is a one-day leave. Days
 * before today (Cairo) can't be picked. The picker works in UTC midnights.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
private fun LeaveDateRangePickerDialog(
    initialFrom: LocalDate?,
    initialTo: LocalDate?,
    onConfirm: (LocalDate, LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = remember { todayInCairo() }
    val firstSelectableMillis = remember(today) { today.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds() }
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialFrom?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds(),
        initialSelectedEndDateMillis = initialTo?.atStartOfDayIn(TimeZone.UTC)?.toEpochMilliseconds(),
        yearRange = today.year..(today.year + 1),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= firstSelectableMillis
            override fun isSelectableYear(year: Int): Boolean = year >= today.year
        }
    )

    fun Long.toUtcDate(): LocalDate = Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            val start = state.selectedStartDateMillis
            TextButton(
                enabled = start != null,
                onClick = {
                    val from = start?.toUtcDate() ?: return@TextButton
                    val to = state.selectedEndDateMillis?.toUtcDate() ?: from
                    onConfirm(from, to)
                }
            ) {
                Text(stringResource(Res.string.confirm), style = smMedium.copy(color = Primary))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel), style = smMedium.copy(color = Gray600))
            }
        }
    ) {
        DateRangePicker(
            state = state,
            title = null,
            showModeToggle = false,
            modifier = Modifier.height(500.sdp)
        )
    }
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun LeaveRequestsContentPreview() {
    LeaveRequestsContent(
        viewState = LeaveRequestsViewState(
            leaves = listOf(
                LeaveRequest(id = 9, dateFrom = "2026-12-20", dateTo = "2026-12-21", type = "planned", reason = "personal", status = "pending", isOverQuota = true),
                LeaveRequest(id = 7, dateFrom = "2026-11-20", dateTo = "2026-11-21", type = "planned", reason = "family", status = "approved"),
                LeaveRequest(id = 5, dateFrom = "2026-11-05", dateTo = "2026-11-05", type = "emergency", reason = "sick", status = "rejected"),
            )
        ),
        today = LocalDate(2026, 12, 1),
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {},
        onNewRequestClick = {},
        onCancelClick = {}
    )
}
