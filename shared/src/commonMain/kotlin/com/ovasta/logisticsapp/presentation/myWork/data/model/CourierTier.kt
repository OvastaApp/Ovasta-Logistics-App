package com.ovasta.logisticsapp.presentation.myWork.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response of `tier`: the internal courier's pay level and what the next one needs.
 *
 * Level 1 is the best (highest rate) and [WORST_TIER_LEVEL] the worst: a promotion lowers the
 * number, a violation raises it. Every courier starts at level 2.
 */
@Serializable
data class CourierTier(
    @SerialName("tier_level") val level: Int? = null,
    // Percent of the delivery fee the courier earns at this level, e.g. 78.0
    @SerialName("rate") val rate: Double? = null,
    @SerialName("is_suspended") val isSuspended: Boolean = false,
    // Set after a severe violation: no promotion before this date
    @SerialName("locked_until") val lockedUntil: String? = null,
    // Null at the top level
    @SerialName("progress_to_next_tier") val progress: TierProgress? = null,
) {
    val isTopLevel: Boolean get() = progress == null || (level != null && level <= BEST_TIER_LEVEL)

    /** The better level [progress] leads to, e.g. 2 from level 3; null at the top. */
    val nextLevel: Int? get() = level?.takeIf { !isTopLevel }?.minus(1)

    companion object {
        const val BEST_TIER_LEVEL = 1
        const val WORST_TIER_LEVEL = 5
    }
}

@Serializable
data class TierProgress(
    @SerialName("clean_days") val cleanDays: ProgressCount? = null,
    @SerialName("orders") val orders: ProgressCount? = null,
    // The average rating the next level needs; null when it needs none
    @SerialName("min_rating") val minRating: Double? = null,
)

@Serializable
data class ProgressCount(
    @SerialName("current") val current: Int = 0,
    @SerialName("required") val required: Int = 0,
) {
    /** 0..1, for a progress bar. */
    val fraction: Float
        get() = if (required <= 0) 1f else (current.toFloat() / required).coerceIn(0f, 1f)

    val isDone: Boolean get() = current >= required
}
