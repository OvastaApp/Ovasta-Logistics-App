package com.ovasta.logisticsapp.presentation.myWork.presentation.violations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Error700
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray500
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.base.Gray800
import com.ovasta.logisticsapp.base.Gray900
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.StatusCanceled
import com.ovasta.logisticsapp.base.StatusDelivered
import com.ovasta.logisticsapp.base.StatusPending
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.components.sharedComposable.EmptyListMessage
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadMoreEffect
import com.ovasta.logisticsapp.base.components.sharedComposable.LoadingMoreIndicator
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.components.sharedComposable.walletCardSurface
import com.ovasta.logisticsapp.base.ext.currentTimeMillis
import com.ovasta.logisticsapp.base.ext.sdp
import com.ovasta.logisticsapp.base.ext.toDisplayDay
import com.ovasta.logisticsapp.base.lgMedium
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.base.smSemiBold
import com.ovasta.logisticsapp.base.xsMedium
import com.ovasta.logisticsapp.presentation.myWork.data.model.Violation
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationAppeal
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationStatus
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationType
import com.ovasta.logisticsapp.presentation.myWork.presentation.components.StatusChip
import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.appeal_button
import com.ovasta.logisticsapp.shared.resources.appeal_button_plain
import com.ovasta.logisticsapp.shared.resources.violation_type_absence_unexcused
import com.ovasta.logisticsapp.shared.resources.violation_type_app_disappearance
import com.ovasta.logisticsapp.shared.resources.violation_type_bad_rating
import com.ovasta.logisticsapp.shared.resources.violation_type_cash_shortage
import com.ovasta.logisticsapp.shared.resources.violation_type_collection_shortage
import com.ovasta.logisticsapp.shared.resources.violation_type_fraud
import com.ovasta.logisticsapp.shared.resources.violation_type_misconduct
import com.ovasta.logisticsapp.shared.resources.violation_type_order_damaged
import com.ovasta.logisticsapp.shared.resources.violation_type_order_late
import com.ovasta.logisticsapp.shared.resources.violation_type_order_late_minor
import com.ovasta.logisticsapp.shared.resources.violation_type_order_rejected
import com.ovasta.logisticsapp.shared.resources.appeal_note_label
import com.ovasta.logisticsapp.shared.resources.appeal_once_hint
import com.ovasta.logisticsapp.shared.resources.appeal_rejected
import com.ovasta.logisticsapp.shared.resources.appeal_send
import com.ovasta.logisticsapp.shared.resources.appeal_title
import com.ovasta.logisticsapp.shared.resources.appeal_window_closes
import com.ovasta.logisticsapp.shared.resources.cancel
import com.ovasta.logisticsapp.shared.resources.duration_hours_minutes
import com.ovasta.logisticsapp.shared.resources.duration_minutes
import com.ovasta.logisticsapp.shared.resources.violation_impact_drop
import com.ovasta.logisticsapp.shared.resources.violation_impact_drop_to
import com.ovasta.logisticsapp.shared.resources.violation_impact_none
import com.ovasta.logisticsapp.shared.resources.violation_impact_not_counted
import com.ovasta.logisticsapp.shared.resources.violation_impact_overturned
import com.ovasta.logisticsapp.shared.resources.violation_impact_pending
import com.ovasta.logisticsapp.shared.resources.violation_impact_suspends
import com.ovasta.logisticsapp.shared.resources.violation_impact_warning
import com.ovasta.logisticsapp.shared.resources.violation_order
import com.ovasta.logisticsapp.shared.resources.violation_status_appealed
import com.ovasta.logisticsapp.shared.resources.violation_status_confirmed
import com.ovasta.logisticsapp.shared.resources.violation_status_expired
import com.ovasta.logisticsapp.shared.resources.violation_status_overturned
import com.ovasta.logisticsapp.shared.resources.violation_status_pending
import com.ovasta.logisticsapp.shared.resources.violation_status_rejected
import com.ovasta.logisticsapp.shared.resources.violation_type_shift_late
import com.ovasta.logisticsapp.shared.resources.violation_type_unknown
import com.ovasta.logisticsapp.shared.resources.violations
import com.ovasta.logisticsapp.shared.resources.violations_empty
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ViolationsScreen(viewModel: ViolationsViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    BaseScreen(viewModel = viewModel) {
        ViolationsContent(
            viewState = viewState,
            nowMillis = rememberNowMillis(),
            onBackClick = { navigator.pop() },
            onRefresh = viewModel::load,
            onLoadMore = viewModel::loadNextPage,
            onAppealClick = viewModel::openAppeal
        )

        viewState.appeal?.let { form ->
            AppealBottomSheet(
                form = form,
                nowMillis = rememberNowMillis(),
                onNoteChange = viewModel::onAppealNoteChange,
                onSubmit = viewModel::submitAppeal,
                onDismiss = viewModel::closeAppeal
            )
        }
    }
}

/** The current time, updated every minute, for the appeal countdowns. */
@Composable
private fun rememberNowMillis(): Long {
    val now by produceState(currentTimeMillis()) {
        while (true) {
            delay(60_000)
            value = currentTimeMillis()
        }
    }
    return now
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViolationsContent(
    viewState: ViolationsViewState,
    nowMillis: Long,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onAppealClick: (Violation) -> Unit,
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(
        listState = listState,
        itemCount = viewState.violations?.size ?: 0,
        hasNextPage = viewState.hasNextPage,
        onLoadMore = onLoadMore
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(title = stringResource(Res.string.violations), onBackButtonPressed = onBackClick)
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
            val violations = viewState.violations
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.sdp),
                verticalArrangement = Arrangement.spacedBy(8.sdp)
            ) {
                if (violations != null) {
                    if (violations.isEmpty()) {
                        item(key = "empty") {
                            EmptyListMessage(message = stringResource(Res.string.violations_empty))
                        }
                    } else {
                        items(violations, key = { it.id }) { violation ->
                            ViolationItem(
                                violation = violation,
                                nowMillis = nowMillis,
                                onAppealClick = { onAppealClick(violation) }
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
private fun ViolationItem(violation: Violation, nowMillis: Long, onAppealClick: () -> Unit) {
    val status = violation.violationStatus
    val (statusLabel, statusColor) = statusChip(status)

    Column(
        modifier = Modifier
            .walletCardSurface()
            .padding(12.sdp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = violationTypeLabel(violation),
                style = smSemiBold.copy(color = Gray800),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.sdp))
            StatusChip(text = stringResource(statusLabel), color = statusColor)
        }

        Spacer(modifier = Modifier.height(4.sdp))
        val details = listOfNotNull(
            violation.orderId?.let { stringResource(Res.string.violation_order, it) },
            violation.createdAt?.toDisplayDay()
        ).joinToString(" · ")
        if (details.isNotEmpty()) {
            Text(text = details, style = xsMedium)
        }

        Spacer(modifier = Modifier.height(6.sdp))
        val (impact, impactColor) = impactText(violation)
        Text(text = impact, style = smMedium.copy(color = impactColor))

        violation.reason?.takeIf { it.isNotBlank() }?.let { reason ->
            Spacer(modifier = Modifier.height(4.sdp))
            Text(text = reason, style = smNormal.copy(color = Gray600))
        }

        if (violation.appeal?.status == APPEAL_REJECTED && status == ViolationStatus.Confirmed) {
            Spacer(modifier = Modifier.height(4.sdp))
            Text(text = stringResource(Res.string.appeal_rejected), style = xsMedium.copy(color = StatusCanceled))
        }

        // The backend's can_appeal decides; the countdown shows only while the assumed window is open
        if (violation.canAppeal(nowMillis)) {
            val deadline = violation.appealDeadlineMillis()?.takeIf { it > nowMillis }
            Spacer(modifier = Modifier.height(10.sdp))
            OutlinedButton(
                onClick = onAppealClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.sdp),
            ) {
                Text(
                    text = if (deadline != null) {
                        stringResource(Res.string.appeal_button, remainingText(deadline - nowMillis))
                    } else {
                        stringResource(Res.string.appeal_button_plain)
                    },
                    style = smMedium.copy(color = Primary)
                )
            }
        }
    }
}

private const val APPEAL_REJECTED = "rejected"

private fun statusChip(status: ViolationStatus): Pair<StringResource, Color> = when (status) {
    ViolationStatus.Pending -> Res.string.violation_status_pending to StatusPending
    ViolationStatus.Confirmed -> Res.string.violation_status_confirmed to StatusCanceled
    ViolationStatus.Appealed -> Res.string.violation_status_appealed to StatusPending
    ViolationStatus.Overturned -> Res.string.violation_status_overturned to StatusDelivered
    ViolationStatus.Rejected -> Res.string.violation_status_rejected to Gray500
    ViolationStatus.Expired, ViolationStatus.Unknown -> Res.string.violation_status_expired to Gray500
}

/**
 * What the violation did, or would do, to the courier's level, e.g. "Level lowered by 2 ·
 * Account suspended" for a confirmed collection shortage. "Lowered" raises the number, since
 * level 1 is the best; "dropped to 5" is the bottom.
 */
@Composable
private fun impactText(violation: Violation): Pair<String, Color> {
    val type = violation.type
    return when (violation.violationStatus) {
        ViolationStatus.Pending -> stringResource(Res.string.violation_impact_pending) to Gray600
        ViolationStatus.Overturned -> stringResource(Res.string.violation_impact_overturned) to StatusDelivered
        ViolationStatus.Rejected, ViolationStatus.Expired ->
            stringResource(Res.string.violation_impact_not_counted) to Gray600
        ViolationStatus.Confirmed, ViolationStatus.Appealed, ViolationStatus.Unknown -> {
            val dropToLevel = type?.dropToLevel
            val tierDrop = type?.tierDrop ?: 0
            val effects = listOfNotNull(
                when {
                    dropToLevel != null -> stringResource(Res.string.violation_impact_drop_to, dropToLevel)
                    tierDrop > 0 -> stringResource(Res.string.violation_impact_drop, tierDrop)
                    else -> null
                },
                if (type?.suspends == true) stringResource(Res.string.violation_impact_suspends) else null
            )
            when {
                effects.isNotEmpty() -> effects.joinToString(" · ") to StatusCanceled
                type?.severity == SEVERITY_WARNING -> stringResource(Res.string.violation_impact_warning) to StatusPending
                else -> stringResource(Res.string.violation_impact_none) to Gray600
            }
        }
    }
}

private const val SEVERITY_WARNING = "warning"

/**
 * The backend sends only the type code, so the app names each one. A code added later shows the
 * backend's name when it sends one, else a plain "Violation".
 */
@Composable
private fun violationTypeLabel(violation: Violation): String {
    violationTypeLabelRes(violation.typeCode ?: violation.type?.code)?.let { return stringResource(it) }
    violation.type?.name?.takeIf { it.isNotBlank() }?.let { return it }
    return stringResource(Res.string.violation_type_unknown)
}

internal fun violationTypeLabelRes(code: String?): StringResource? = when (code) {
    "SHIFT_LATE" -> Res.string.violation_type_shift_late
    "ORDER_LATE" -> Res.string.violation_type_order_late
    "ORDER_LATE_MINOR" -> Res.string.violation_type_order_late_minor
    "ORDER_REJECTED" -> Res.string.violation_type_order_rejected
    "BAD_RATING" -> Res.string.violation_type_bad_rating
    "ORDER_DAMAGED" -> Res.string.violation_type_order_damaged
    "APP_DISAPPEARANCE" -> Res.string.violation_type_app_disappearance
    "ABSENCE_UNEXCUSED" -> Res.string.violation_type_absence_unexcused
    "MISCONDUCT" -> Res.string.violation_type_misconduct
    "FRAUD" -> Res.string.violation_type_fraud
    // A shortfall over a whole shift's cash float
    "CASH_SHORTAGE" -> Res.string.violation_type_cash_shortage
    // Less entered than was collected on one order
    "COLLECTION_SHORTAGE" -> Res.string.violation_type_collection_shortage
    else -> null
}

/** "5h 12m", or "12m" under an hour. */
@Composable
private fun remainingText(millis: Long): String {
    val totalMinutes = (millis / 60_000).coerceAtLeast(1)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) {
        stringResource(Res.string.duration_hours_minutes, hours.toInt(), minutes.toInt())
    } else {
        stringResource(Res.string.duration_minutes, minutes.toInt())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppealBottomSheet(
    form: AppealFormState,
    nowMillis: Long,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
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
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.appeal_title),
                style = lgMedium.copy(color = Gray900),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.sdp))
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = violationTypeLabel(form.violation),
                style = smNormal.copy(color = Gray500),
                textAlign = TextAlign.Center,
            )
            form.violation.appealDeadlineMillis()?.takeIf { it > nowMillis }?.let { deadline ->
                Spacer(modifier = Modifier.height(4.sdp))
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(Res.string.appeal_window_closes, remainingText(deadline - nowMillis)),
                    style = xsMedium.copy(color = StatusPending),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(16.sdp))
            // Held here, not read back from the ViewModel: on iOS a keystroke that lands before
            // the StateFlow round-trip resets the input to the older text, the caret ends up in
            // the wrong place and Arabic letters come out of order
            var note by remember(form.violation.id) { mutableStateOf(TextFieldValue(form.note)) }
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    onNoteChange(it.text)
                },
                textStyle = mdMedium,
                label = { Text(stringResource(Res.string.appeal_note_label), style = xsMedium) },
                isError = form.serverError != null,
                supportingText = form.serverError?.let { { Text(it, style = xsMedium.copy(color = Error700)) } },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.sdp))
            Text(text = stringResource(Res.string.appeal_once_hint), style = xsMedium)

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
                        Text(text = stringResource(Res.string.appeal_send), style = smMedium.copy(color = Base_white))
                    }
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true, locale = "ar")
@Composable
fun ViolationsContentPreview() {
    ViolationsContent(
        viewState = ViolationsViewState(
            violations = listOf(
                Violation(
                    id = 52, typeCode = "BAD_RATING", orderId = 4821, status = "pending",
                    createdAt = "2026-11-30T09:00:00.000000Z", type = ViolationType(code = "BAD_RATING", needsAdminConfirm = true)
                ),
                Violation(
                    id = 51, typeCode = "SHIFT_LATE", status = "confirmed",
                    decidedAt = "2026-12-01T08:05:00.000000Z", createdAt = "2026-12-01T08:05:00.000000Z",
                    type = ViolationType(code = "SHIFT_LATE", tierDrop = 1)
                ),
                Violation(
                    id = 50, typeCode = "COLLECTION_SHORTAGE", orderId = 4790, status = "confirmed",
                    createdAt = "2026-11-28T18:00:00.000000Z",
                    type = ViolationType(code = "COLLECTION_SHORTAGE", severity = "severe", tierDrop = 2, suspends = true)
                ),
                Violation(
                    id = 40, typeCode = "SHIFT_LATE", status = "overturned",
                    createdAt = "2026-10-12T08:05:00.000000Z", type = ViolationType(code = "SHIFT_LATE", tierDrop = 1),
                    appeal = ViolationAppeal(id = 3, status = "approved")
                ),
            )
        ),
        nowMillis = 0L,
        onBackClick = {},
        onRefresh = {},
        onLoadMore = {},
        onAppealClick = {}
    )
}
