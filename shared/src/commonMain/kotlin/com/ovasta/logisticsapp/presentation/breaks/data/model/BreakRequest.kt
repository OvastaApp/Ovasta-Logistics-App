package com.ovasta.logisticsapp.presentation.breaks.data.model

import com.ovasta.logisticsapp.base.ext.toEpochMillisOrNull
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveStatus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** One row of `break-requests`: a short break inside a shift, which an admin approves. */
@Serializable
data class BreakRequest(
    @SerialName("id") val id: Int = 0,
    @SerialName("shift_id") val shiftId: Int? = null,
    @SerialName("start_at") val startAt: String? = null,
    @SerialName("end_at") val endAt: String? = null,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("reason") val reason: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("decided_by") val decidedBy: JsonElement? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
) {
    // Same statuses as a leave request: pending, approved, rejected, cancelled
    val breakStatus: LeaveStatus get() = LeaveStatus.fromApi(status)

    /** The backend lets a pending or approved break be cancelled until it starts. */
    fun canCancel(nowMillis: Long): Boolean {
        val start = startAt?.toEpochMillisOrNull() ?: return false
        return (breakStatus == LeaveStatus.Pending || breakStatus == LeaveStatus.Approved) && start > nowMillis
    }
}

@Serializable
data class NewBreakRequest(
    // Cairo time without an offset, e.g. "2026-12-01T15:30:00"
    @SerialName("start_at") val startAt: String,
    @SerialName("duration_minutes") val durationMinutes: Int,
    @SerialName("reason") val reason: String? = null,
)

/** [date] at [time] as the backend's `start_at`, e.g. "2026-12-01T15:30:00". */
fun breakStartAt(date: LocalDate, time: LocalTime): String {
    val hour = time.hour.toString().padStart(2, '0')
    val minute = time.minute.toString().padStart(2, '0')
    return "${date}T$hour:$minute:00"
}
