package com.ovasta.logisticsapp.presentation.myWork.data.model

import com.ovasta.logisticsapp.base.ext.toEpochMillisOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One row of `violations`: something that affected, or may affect, the courier's tier. */
@Serializable
data class Violation(
    @SerialName("id") val id: Int = 0,
    @SerialName("type_code") val typeCode: String? = null,
    @SerialName("order_type") val orderType: String? = null,
    @SerialName("order_id") val orderId: Int? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("reason") val reason: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("tier_before") val tierBefore: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("type") val type: ViolationType? = null,
    @SerialName("appeal") val appeal: ViolationAppeal? = null,
    // The backend's answer to whether an appeal is allowed now; null from a backend without it
    @SerialName("can_appeal") val canAppealNow: Boolean? = null,
) {
    val violationStatus: ViolationStatus get() = ViolationStatus.fromApi(status)

    /**
     * When the appeal window of a confirmed violation closes, or null when it can't be appealed,
     * for the countdown. The window is admin-configurable (24h by default) and isn't sent, so it's
     * assumed here.
     */
    fun appealDeadlineMillis(): Long? {
        if (violationStatus != ViolationStatus.Confirmed || appeal != null) return null
        val confirmedAt = (decidedAt ?: createdAt)?.toEpochMillisOrNull() ?: return null
        return confirmedAt + APPEAL_WINDOW_MILLIS
    }

    /** The backend's `can_appeal` decides; without it, a confirmed violation inside its window. */
    fun canAppeal(nowMillis: Long): Boolean =
        canAppealNow ?: (appealDeadlineMillis()?.let { nowMillis < it } == true)

    companion object {
        const val APPEAL_WINDOW_MILLIS = 24 * 60 * 60 * 1000L
    }
}

@Serializable
data class ViolationType(
    @SerialName("code") val code: String? = null,
    // Not in the documented response; used when the backend sends a display name
    @SerialName("name") val name: String? = null,
    @SerialName("severity") val severity: String? = null,
    @SerialName("tier_drop") val tierDrop: Int? = null,
    @SerialName("drop_to_level") val dropToLevel: Int? = null,
    @SerialName("needs_admin_confirm") val needsAdminConfirm: Boolean = false,
    @SerialName("suspends") val suspends: Boolean = false,
)

@Serializable
data class ViolationAppeal(
    @SerialName("id") val id: Int = 0,
    @SerialName("courier_note") val courierNote: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
)

@Serializable
data class AppealRequest(
    @SerialName("courier_note") val courierNote: String,
)

enum class ViolationStatus {
    Pending, Confirmed, Rejected, Expired, Appealed, Overturned, Unknown;

    companion object {
        fun fromApi(value: String?): ViolationStatus = when (value) {
            "pending" -> Pending
            "confirmed" -> Confirmed
            "rejected" -> Rejected
            "expired" -> Expired
            "appealed" -> Appealed
            "overturned" -> Overturned
            else -> Unknown
        }
    }
}
