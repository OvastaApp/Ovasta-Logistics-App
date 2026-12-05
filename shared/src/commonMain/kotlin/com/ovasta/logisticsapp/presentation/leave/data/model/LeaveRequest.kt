package com.ovasta.logisticsapp.presentation.leave.data.model

import com.ovasta.logisticsapp.base.ext.SERVER_TIME_ZONE
import com.ovasta.logisticsapp.base.ext.toServerDayOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.atStartOfDayIn
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlin.time.ExperimentalTime

private const val PLANNED_NOTICE_MILLIS = 12 * 60 * 60 * 1000L

enum class LeaveType { Planned, Emergency }

/**
 * What the backend will most likely call a leave starting on [dateFrom]: planned with at least
 * 12 hours' notice before that day starts in Cairo, emergency otherwise. Only shown as a hint;
 * the backend decides (it knows the shift times).
 */
@OptIn(ExperimentalTime::class)
fun expectedLeaveType(dateFrom: LocalDate, nowMillis: Long): LeaveType {
    val startMillis = dateFrom.atStartOfDayIn(SERVER_TIME_ZONE).toEpochMilliseconds()
    return if (startMillis - nowMillis >= PLANNED_NOTICE_MILLIS) LeaveType.Planned else LeaveType.Emergency
}

/** One row of `leave-requests`. */
@Serializable
data class LeaveRequest(
    @SerialName("id") val id: Int = 0,
    @SerialName("date_from") val dateFrom: String? = null,
    @SerialName("date_to") val dateTo: String? = null,
    // "planned" or "emergency", decided by the backend from the notice given
    @SerialName("type") val type: String? = null,
    @SerialName("reason") val reason: String? = null,
    @SerialName("note") val note: String? = null,
    @SerialName("status") val status: String? = null,
    // An admin id or object; null when the backend decided on its own
    @SerialName("decided_by") val decidedBy: JsonElement? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("is_over_quota") val isOverQuota: Boolean = false,
) {
    val leaveStatus: LeaveStatus get() = LeaveStatus.fromApi(status)

    val leaveType: LeaveType? get() = when (type) {
        "planned" -> LeaveType.Planned
        "emergency" -> LeaveType.Emergency
        else -> null
    }

    val startDate: LocalDate? get() = dateFrom?.toServerDayOrNull()

    val endDate: LocalDate? get() = dateTo?.toServerDayOrNull()

    // A pending planned leave whose day arrives is approved by the backend with no decider
    val isAutoApproved: Boolean
        get() = leaveStatus == LeaveStatus.Approved && (decidedBy == null || decidedBy is JsonNull)

    /** The backend lets a pending or approved leave be cancelled until its first day. */
    fun canCancel(today: LocalDate): Boolean {
        val start = startDate ?: return false
        return (leaveStatus == LeaveStatus.Pending || leaveStatus == LeaveStatus.Approved) && start > today
    }
}

@Serializable
data class NewLeaveRequest(
    @SerialName("date_from") val dateFrom: String,
    @SerialName("date_to") val dateTo: String,
    @SerialName("reason") val reason: String,
    @SerialName("note") val note: String? = null,
)

enum class LeaveStatus {
    Pending, Approved, Rejected, Cancelled, Unknown;

    companion object {
        fun fromApi(value: String?): LeaveStatus = when (value) {
            "pending" -> Pending
            "approved" -> Approved
            "rejected" -> Rejected
            "cancelled" -> Cancelled
            else -> Unknown
        }
    }
}

enum class LeaveReason(val apiValue: String) {
    Sick("sick"), Personal("personal"), Family("family"), Other("other");

    companion object {
        fun fromApi(value: String?): LeaveReason? = entries.firstOrNull { it.apiValue == value }
    }
}
