package com.ovasta.logisticsapp.presentation.myWork

import com.ovasta.logisticsapp.base.ext.toEpochMillisOrNull
import com.ovasta.logisticsapp.data.ApiResponse
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.apiJson
import com.ovasta.logisticsapp.presentation.breaks.data.model.BreakRequest
import com.ovasta.logisticsapp.presentation.breaks.data.model.NewBreakRequest
import com.ovasta.logisticsapp.presentation.breaks.data.model.breakStartAt
import com.ovasta.logisticsapp.presentation.breaks.presentation.NewBreakFormState
import com.ovasta.logisticsapp.presentation.home.data.model.HomeData
import com.ovasta.logisticsapp.presentation.nav.BreakRequests
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveStatus
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveType
import com.ovasta.logisticsapp.presentation.leave.data.model.NewLeaveRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.expectedLeaveType
import com.ovasta.logisticsapp.presentation.myWork.data.TierChange
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.presentation.myWork.data.model.Violation
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationAppeal
import com.ovasta.logisticsapp.presentation.myWork.data.model.ViolationStatus
import com.ovasta.logisticsapp.presentation.myWork.presentation.violations.violationTypeLabelRes
import com.ovasta.logisticsapp.presentation.nav.LeaveRequests
import com.ovasta.logisticsapp.presentation.nav.MyWork
import com.ovasta.logisticsapp.presentation.nav.PendingDeepLink
import com.ovasta.logisticsapp.presentation.nav.Profile
import com.ovasta.logisticsapp.presentation.nav.TaskDetails
import com.ovasta.logisticsapp.presentation.nav.Violations
import com.ovasta.logisticsapp.presentation.nav.Wallet
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpStatus
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawAmountError
import com.ovasta.logisticsapp.presentation.profile.data.model.validateWithdrawAmount
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The new internal-courier endpoints, decoded from the backend guide's sample responses. */
class CourierFeaturesTest {

    @Test
    fun decodesTierWithProgress() {
        val tier = apiJson.decodeFromString<ApiResponse<CourierTier?>>(
            """
            {"status":200,"data":{"tier_level":3,"rate":78.00,"is_suspended":false,"locked_until":null,
             "progress_to_next_tier":{"clean_days":{"current":4,"required":7},
                                      "orders":{"current":62,"required":100},"min_rating":4.5}}}
            """
        ).data!!
        assertEquals(3, tier.level)
        assertEquals(78.0, tier.rate)
        assertFalse(tier.isSuspended)
        assertFalse(tier.isTopLevel)
        assertEquals(4, tier.progress?.cleanDays?.current)
        assertEquals(0.62f, tier.progress?.orders?.fraction)
        assertEquals(4.5, tier.progress?.minRating)
        // Level 1 is the best, so level 3 works toward level 2
        assertEquals(2, tier.nextLevel)
    }

    @Test
    fun levelOneIsTheTopTierAndHasNoProgress() {
        val tier = apiJson.decodeFromString<CourierTier>(
            """{"tier_level":1,"rate":85,"is_suspended":true,"locked_until":"2026-12-20","progress_to_next_tier":null}"""
        )
        assertTrue(tier.isTopLevel)
        assertNull(tier.nextLevel)
        assertTrue(tier.isSuspended)
        assertEquals("2026-12-20", tier.lockedUntil)
    }

    @Test
    fun aLowerLevelNumberIsAPromotion() {
        assertTrue(TierChange(from = 3, to = 2).isPromotion)
        assertFalse(TierChange(from = 2, to = 5).isPromotion)
        assertFalse(TierChange(from = 1, to = 2).isPromotion)
    }

    @Test
    fun everyViolationTypeCodeHasALabel() {
        val codes = listOf(
            "SHIFT_LATE", "ORDER_LATE", "ORDER_LATE_MINOR", "ORDER_REJECTED", "BAD_RATING",
            "ORDER_DAMAGED", "APP_DISAPPEARANCE", "ABSENCE_UNEXCUSED", "MISCONDUCT", "FRAUD",
            "CASH_SHORTAGE", "COLLECTION_SHORTAGE",
        )
        codes.forEach { assertNotNull(violationTypeLabelRes(it), it) }
        assertEquals(codes.size, codes.map { violationTypeLabelRes(it) }.toSet().size)
        // An order's collection shortage isn't the shift's cash shortage
        assertNotEquals(violationTypeLabelRes("CASH_SHORTAGE"), violationTypeLabelRes("COLLECTION_SHORTAGE"))
        assertNull(violationTypeLabelRes("SOMETHING_NEW"))
    }

    @Test
    fun decodesASuspendingCollectionShortage() {
        val violation = apiJson.decodeFromString<Violation>(
            """{"id":60,"type_code":"COLLECTION_SHORTAGE","order_type":"delivery","order_id":5521,"status":"confirmed",
               "type":{"code":"COLLECTION_SHORTAGE","severity":"severe","tier_drop":2,"drop_to_level":null,
                       "needs_admin_confirm":false,"suspends":true},"appeal":null}"""
        )
        assertEquals(2, violation.type?.tierDrop)
        assertTrue(violation.type?.suspends == true)
        assertEquals(5521, violation.orderId)
    }

    @Test
    fun decodesWalletAndHomeAvailableBalance() {
        val wallet = apiJson.decodeFromString<WalletSummary>(
            """{"wallet_balance":0.000,"wallet_available_balance":142.500,"daily_profit":12.400,"max_wallet_negative_amount":-50}"""
        )
        assertEquals(142.5, wallet.availableBalance)
        assertEquals(12.4, wallet.dailyProfit)

        val home = apiJson.decodeFromString<HomeData>(
            """{"courier":{"id":301,"is_outsource":false},"wallet_balance":0,"wallet_available_balance":142.5,
               "daily_profit":12.4,"wallet_warning":null}"""
        )
        assertEquals(142.5, home.walletAvailableBalance)
        assertEquals(false, home.courier?.isOutsource)
    }

    @Test
    fun decodesViolationsPage() {
        val page = apiJson.decodeFromString<ApiResponse<PaginatedData<Violation>?>>(
            """
            {"status":200,"data":{"data":[{"id":51,"type_code":"SHIFT_LATE","order_type":null,"order_id":null,
              "status":"confirmed","reason":null,"decision_deadline":null,
              "decided_at":"2026-11-20T08:05:00.000000Z","tier_before":3,"created_at":"2026-11-20T08:05:00.000000Z",
              "type":{"code":"SHIFT_LATE","severity":"light","tier_drop":1,"drop_to_level":null,
                      "needs_admin_confirm":false,"suspends":false},"appeal":null}],
              "current_page":1,"per_page":20,"total":1}}
            """
        ).data!!
        val violation = page.data!!.single()
        assertEquals(ViolationStatus.Confirmed, violation.violationStatus)
        assertEquals(1, violation.type?.tierDrop)
        assertFalse(page.hasNextPage)
    }

    @Test
    fun confirmedViolationCanBeAppealedFor24Hours() {
        val confirmedAt = "2026-11-20T08:05:00.000000Z"
        val confirmedMillis = confirmedAt.toEpochMillisOrNull()!!
        val violation = Violation(id = 1, status = "confirmed", decidedAt = confirmedAt)

        assertEquals(confirmedMillis + Violation.APPEAL_WINDOW_MILLIS, violation.appealDeadlineMillis())
        assertTrue(violation.canAppeal(confirmedMillis + Violation.APPEAL_WINDOW_MILLIS - 1))
        assertFalse(violation.canAppeal(confirmedMillis + Violation.APPEAL_WINDOW_MILLIS))
    }

    @Test
    fun onlyAnUnappealedConfirmedViolationCanBeAppealed() {
        val at = "2026-11-20T08:05:00.000000Z"
        val now = at.toEpochMillisOrNull()!!
        assertFalse(Violation(id = 1, status = "pending", createdAt = at).canAppeal(now))
        assertFalse(Violation(id = 1, status = "appealed", decidedAt = at).canAppeal(now))
        assertFalse(
            Violation(id = 1, status = "confirmed", decidedAt = at, appeal = ViolationAppeal(id = 9, status = "rejected"))
                .canAppeal(now)
        )
    }

    @Test
    fun theBackendsCanAppealDecides() {
        val at = "2026-11-29T21:42:32.000000Z"
        val now = at.toEpochMillisOrNull()!!
        val confirmed = apiJson.decodeFromString<Violation>(
            """{"id":6,"type_code":"MISCONDUCT","status":"confirmed","decided_at":"$at","can_appeal":false,
               "type":{"code":"MISCONDUCT","severity":"severe","tier_drop":null,"drop_to_level":5},"appeal":null}"""
        )
        // Inside the assumed 24h window, but the backend says no
        assertFalse(confirmed.canAppeal(now))
        // Straight to the bottom level
        assertEquals(CourierTier.WORST_TIER_LEVEL, confirmed.type?.dropToLevel)

        // Outside the assumed window, but the backend says yes
        assertTrue(confirmed.copy(canAppealNow = true).canAppeal(now + 2 * Violation.APPEAL_WINDOW_MILLIS))
    }

    @Test
    fun decodesBreakRequestsAndTheirCancelRule() {
        val request = apiJson.decodeFromString<ApiResponse<PaginatedData<BreakRequest>?>>(
            """
            {"status":200,"data":{"data":[{"id":14,"shift_id":204,"start_at":"2026-12-01T15:30:00.000000Z",
              "end_at":"2026-12-01T16:00:00.000000Z","duration_minutes":30,"reason":null,"status":"pending",
              "decided_by":null,"decided_at":null}]}}
            """
        ).data!!.data!!.single()
        val start = "2026-12-01T15:30:00Z".toEpochMillisOrNull()!!
        assertEquals(30, request.durationMinutes)
        assertEquals(LeaveStatus.Pending, request.breakStatus)
        assertTrue(request.canCancel(start - 1))
        assertFalse(request.canCancel(start))
        assertFalse(request.copy(status = "rejected").canCancel(start - 1))
    }

    @Test
    fun newBreakIsSentInCairoTimeWithoutAnOffset() {
        assertEquals("2026-12-01T09:05:00", breakStartAt(LocalDate(2026, 12, 1), LocalTime(9, 5)))
        val json = apiJson.encodeToString(
            NewBreakRequest.serializer(),
            NewBreakRequest(startAt = "2026-12-01T15:30:00", durationMinutes = 30)
        )
        assertEquals("""{"start_at":"2026-12-01T15:30:00","duration_minutes":30}""", json)
    }

    @Test
    fun aNewBreakStartsOnTheFiveMinuteMarkAfterFiveMinutes() {
        // 13:02 UTC is 15:02 in Cairo; five minutes later, rounded up to the mark, is 15:10
        val now = "2026-12-01T13:02:30Z".toEpochMillisOrNull()!!
        val form = NewBreakFormState.startingSoon(now)
        assertEquals(LocalDate(2026, 12, 1), form.startDate)
        assertEquals(LocalTime(15, 10), form.startTime)
        assertNull(form.durationMinutes)
        assertFalse(form.canSubmit)
    }

    @Test
    fun decodesLeaveRequestsAndTheAutoApprovedCase() {
        val leaves = apiJson.decodeFromString<ApiResponse<PaginatedData<LeaveRequest>?>>(
            """
            {"status":200,"data":{"data":[
              {"id":7,"shift_id":204,"date_from":"2026-11-20","date_to":"2026-11-21","type":"planned",
               "reason":"personal","note":null,"attachment":null,"status":"approved","decided_by":null,
               "decided_at":"2026-11-19T20:00:00.000000Z","is_over_quota":false},
              {"id":8,"date_from":"2026-11-25","date_to":"2026-11-25","type":"emergency","reason":"sick",
               "status":"approved","decided_by":12,"is_over_quota":true}]}}
            """
        ).data!!.data!!
        assertTrue(leaves[0].isAutoApproved)
        assertEquals(LeaveType.Planned, leaves[0].leaveType)
        assertFalse(leaves[1].isAutoApproved)
        assertTrue(leaves[1].isOverQuota)
        assertEquals(LeaveType.Emergency, leaves[1].leaveType)
    }

    @Test
    fun leaveCanBeCancelledOnlyWhilePendingOrApprovedAndNotStarted() {
        val today = LocalDate(2026, 12, 1)
        val future = "2026-12-05"
        assertTrue(LeaveRequest(status = "pending", dateFrom = future).canCancel(today))
        assertTrue(LeaveRequest(status = "approved", dateFrom = future).canCancel(today))
        assertFalse(LeaveRequest(status = "rejected", dateFrom = future).canCancel(today))
        assertFalse(LeaveRequest(status = "pending", dateFrom = "2026-12-01").canCancel(today))
        // Some servers send the day as its midnight in their own time zone (here UTC+4)
        val sentAsTimestamp = LeaveRequest(status = "pending", dateFrom = "2026-12-04T20:00:00.000000Z")
        assertEquals(LocalDate(2026, 12, 5), sentAsTimestamp.startDate)
        assertTrue(sentAsTimestamp.canCancel(today))
        assertEquals(LeaveStatus.Cancelled, LeaveRequest(status = "cancelled").leaveStatus)
    }

    @Test
    fun leaveIsPlannedWithTwelveHoursNoticeInCairo() {
        // 2026-12-05 starts at 2026-12-04T22:00Z in Cairo (UTC+2)
        val dayStart = "2026-12-04T22:00:00Z".toEpochMillisOrNull()!!
        val hour = 60 * 60 * 1000L
        val day = LocalDate(2026, 12, 5)
        assertEquals(LeaveType.Planned, expectedLeaveType(day, dayStart - 12 * hour))
        assertEquals(LeaveType.Emergency, expectedLeaveType(day, dayStart - 12 * hour + 1))
    }

    @Test
    fun newLeaveRequestLeavesOutAnEmptyNote() {
        val json = apiJson.encodeToString(
            NewLeaveRequest.serializer(),
            NewLeaveRequest(dateFrom = "2026-12-05", dateTo = "2026-12-06", reason = "sick")
        )
        assertEquals("""{"date_from":"2026-12-05","date_to":"2026-12-06","reason":"sick"}""", json)
    }

    @Test
    fun withdrawAmountHasAMinimumButNoUpperLimit() {
        assertEquals(WithdrawAmountError.Empty, validateWithdrawAmount(null))
        assertEquals(WithdrawAmountError.BelowMinimum, validateWithdrawAmount(0.0))
        assertNull(validateWithdrawAmount(0.01))
        // More than the available balance is allowed
        assertNull(validateWithdrawAmount(100_000.0))
    }

    @Test
    fun pushTypesOpenTheirScreens() {
        assertNull(PendingDeepLink.routeFor("new_order", "12"))
        assertEquals(TaskDetails(12), PendingDeepLink.routeFor("order_updated", "12"))
        assertEquals(Violations, PendingDeepLink.routeFor("violation", null))
        assertEquals(Violations, PendingDeepLink.routeFor("appeal_decision", "3"))
        assertEquals(LeaveRequests, PendingDeepLink.routeFor("leave_decision", null))
        assertEquals(BreakRequests, PendingDeepLink.routeFor("break_decision", null))
        assertEquals(listOf(Profile, BreakRequests), PendingDeepLink.backStackFor(BreakRequests))
        assertEquals(MyWork, PendingDeepLink.routeFor("tier_change", null))
        assertEquals(Wallet, PendingDeepLink.routeFor("withdrawal", null))
        assertNull(PendingDeepLink.routeFor("unknown", null))

        assertEquals(listOf(MyWork, Violations), PendingDeepLink.backStackFor(Violations))
        assertEquals(listOf(Profile, LeaveRequests), PendingDeepLink.backStackFor(LeaveRequests))
        assertEquals(listOf(TaskDetails(5)), PendingDeepLink.backStackFor(TaskDetails(5)))
    }

    @Test
    fun decodesWithdrawalRequests() {
        // The backend's sample `wallet/withdrawals` page
        val page = apiJson.decodeFromString<ApiResponse<PaginatedData<WithdrawalRequest>?>>(
            """
            {"status":200,"data":{"current_page":1,"data":[
              {"id":57,"amount":300.000,"adjusted_amount":null,"adjustment_reason":null,"status":1,
               "rejection_reason":null,"processed_at":null,"created_at":"2026-12-06T14:22:10.000000Z"},
              {"id":52,"amount":500.000,"adjusted_amount":450.000,"adjustment_reason":"تم خصم رسوم إدارية",
               "status":2,"rejection_reason":null,"processed_at":"2026-12-04T09:10:00.000000Z",
               "created_at":"2026-12-03T18:05:44.000000Z"},
              {"id":48,"amount":200.000,"adjusted_amount":null,"adjustment_reason":null,"status":3,
               "rejection_reason":"الرصيد غير كافي","processed_at":"2026-12-01T11:00:00.000000Z",
               "created_at":"2026-11-30T20:15:32.000000Z"}],
             "first_page_url":"http://api.example.com/logistics/wallet/withdrawals?page=1","from":1,"last_page":1,
             "next_page_url":null,"per_page":20,"prev_page_url":null,"to":3,"total":3}}
            """
        ).data!!
        val requests = page.data!!
        assertEquals(3, page.total)
        assertFalse(page.hasNextPage)
        assertEquals(listOf(TopUpStatus.PENDING, TopUpStatus.APPROVED, TopUpStatus.REJECTED), requests.map { TopUpStatus.fromId(it.status) })
        assertEquals(300.0, requests[0].amount)
        assertEquals(450.0, requests[1].adjustedAmount)
        assertEquals("تم خصم رسوم إدارية", requests[1].adjustmentReason)
        assertEquals("الرصيد غير كافي", requests[2].rejectionReason)
    }
}
