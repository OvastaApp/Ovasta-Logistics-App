package com.ovasta.logisticsapp.presentation.myWork.data

import com.ovasta.logisticsapp.data.User
import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.data.setting.data.datastore.SessionStore
import com.ovasta.logisticsapp.presentation.home.data.IHomeServerRemoteDataSource
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/** What the screens need to know about the logged-in courier, from `home` and `tier`. */
data class CourierStatus(
    /** Null until read from the saved user or `home`. */
    val isOutsource: Boolean? = null,
    /** Outsource couriers only: a message about their debit wallet. */
    val walletWarning: String? = null,
    val availableBalance: Double? = null,
    /** Earned today; joins [availableBalance] after midnight (Cairo). */
    val todayEarnings: Double? = null,
    /** Internal couriers only; null until loaded. */
    val tier: CourierTier? = null,
) {
    val isInternal: Boolean get() = isOutsource == false
    val isSuspended: Boolean get() = tier?.isSuspended == true
}

/** A tier level different from the one the courier last saw. */
data class TierChange(val from: Int, val to: Int) {
    // Level 1 is the best, so moving up lowers the number
    val isPromotion: Boolean get() = to < from
}

/**
 * The single source of [CourierStatus] for Home, My Work and the wallet, so they never disagree.
 * Outsource couriers keep the app they had: their `tier` is never requested.
 */
class CourierStatusRepository(
    private val homeDataSource: IHomeServerRemoteDataSource,
    private val myWorkRepository: IMyWorkRepository,
    private val settingsRepository: ISettingsRepository,
    private val sessionStore: SessionStore,
) {
    private val _status = MutableStateFlow(CourierStatus())
    val status: StateFlow<CourierStatus> = _status.asStateFlow()

    /** Fills [CourierStatus.isOutsource] from the saved user, so screens can choose before `home` answers. */
    suspend fun loadSavedOutsourceFlag(): Boolean? {
        _status.value.isOutsource?.let { return it }
        val saved = settingsRepository.getUseData()?.isOutsource
        _status.update { if (it.isOutsource == null) it.copy(isOutsource = saved) else it }
        return _status.value.isOutsource
    }

    /** Loads `home`. Throws if it fails. */
    suspend fun refreshHome() {
        val home = homeDataSource.getHome().data ?: return
        val isOutsource = home.courier?.isOutsource ?: loadSavedOutsourceFlag()
        _status.update {
            it.copy(
                isOutsource = isOutsource,
                walletWarning = home.walletWarning?.takeIf { warning -> warning.isNotBlank() && isOutsource == true },
                availableBalance = home.walletAvailableBalance ?: it.availableBalance,
                todayEarnings = home.dailyProfit ?: it.todayEarnings,
                tier = it.tier.takeIf { isOutsource == false },
            )
        }
        isOutsource?.let { saveOutsourceFlag(it) }
    }

    /** Loads `tier` for an internal courier; does nothing for an outsource one. Throws if it fails. */
    suspend fun refreshTier() {
        if (loadSavedOutsourceFlag() != false) return
        val tier = myWorkRepository.getTier()
        _status.update { it.copy(tier = tier) }
    }

    /** Home's refresh: `home` errors are thrown, a `tier` error only keeps the last tier. */
    suspend fun refresh() {
        refreshHome()
        runCatching { refreshTier() }
    }

    fun onWalletLoaded(wallet: WalletSummary) {
        _status.update {
            it.copy(
                availableBalance = wallet.availableBalance ?: it.availableBalance,
                todayEarnings = wallet.dailyProfit ?: it.todayEarnings,
            )
        }
    }

    /**
     * The change since the courier last saw their level, once: the current level is saved as
     * seen. Null the first time (nothing to compare) and when it hasn't changed.
     */
    suspend fun takeTierChange(): TierChange? {
        val level = _status.value.tier?.level ?: return null
        val lastSeen = sessionStore.data.first().lastSeenTierLevel
        if (lastSeen == level) return null
        sessionStore.update { it.copy(lastSeenTierLevel = level) }
        return lastSeen?.let { TierChange(from = it, to = level) }
    }

    /** Forgets the courier on logout, so the next account starts empty. */
    fun clear() {
        _status.value = CourierStatus()
    }

    private suspend fun saveOutsourceFlag(isOutsource: Boolean) {
        val user = settingsRepository.getUseData() ?: return
        if (user.isOutsource == isOutsource) return
        settingsRepository.saveUserData(user.withOutsource(isOutsource))
    }

    private fun User.withOutsource(isOutsource: Boolean) = User(
        id = id,
        deliveryId = deliveryId,
        districtId = districtId,
        name = name,
        mobile = mobile,
        email = email,
        userTypeId = userTypeId,
        available = available,
        isOutsource = isOutsource,
        token = token,
    )
}
