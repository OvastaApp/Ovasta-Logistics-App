package com.ovasta.logisticsapp.presentation.nav

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The screen a tapped push notification should open. The platform reports the tap (Android:
 * MainActivity from the tap intent's extras; iOS: the AppDelegate's didReceive) and AppNavHost
 * opens it once the courier is logged in.
 */
object PendingDeepLink {
    // Keys and values of the push's data payload (see the backend payload in KMP_MIGRATION_PLAN.md)
    const val KEY_TYPE = "type"
    const val KEY_ORDER_ID = "order_id"
    const val TYPE_NEW_ORDER = "new_order"
    const val TYPE_VIOLATION = "violation"
    const val TYPE_APPEAL_DECISION = "appeal_decision"
    const val TYPE_LEAVE_DECISION = "leave_decision"
    const val TYPE_BREAK_DECISION = "break_decision"
    const val TYPE_TIER_CHANGE = "tier_change"
    const val TYPE_WITHDRAWAL = "withdrawal"

    private val _route = MutableStateFlow<Any?>(null)

    /** The back stack key to open, e.g. [TaskDetails] or [Violations]; null when none. */
    val route: StateFlow<Any?> = _route.asStateFlow()

    fun onNotificationTapped(type: String?, orderId: String?) {
        routeFor(type, orderId)?.let { _route.value = it }
    }

    fun consume() {
        _route.value = null
    }

    /**
     * A new order isn't the courier's yet, so its tap only opens the app: Home shows its alert
     * sheet from Firestore. Any other push with an order id opens that order.
     */
    fun routeFor(type: String?, orderId: String?): Any? = when (type) {
        TYPE_NEW_ORDER -> null
        TYPE_VIOLATION, TYPE_APPEAL_DECISION -> Violations
        TYPE_LEAVE_DECISION -> LeaveRequests
        TYPE_BREAK_DECISION -> BreakRequests
        TYPE_TIER_CHANGE -> MyWork
        TYPE_WITHDRAWAL -> Wallet
        else -> orderId?.toIntOrNull()?.let { TaskDetails(it) }
    }

    /**
     * What goes on top of Home to show [route], so back leads where it would in the app: a
     * violation through My Work, a leave request through Profile.
     */
    fun backStackFor(route: Any): List<Any> = when (route) {
        Violations -> listOf(MyWork, Violations)
        LeaveRequests -> listOf(Profile, LeaveRequests)
        BreakRequests -> listOf(Profile, BreakRequests)
        else -> listOf(route)
    }
}
