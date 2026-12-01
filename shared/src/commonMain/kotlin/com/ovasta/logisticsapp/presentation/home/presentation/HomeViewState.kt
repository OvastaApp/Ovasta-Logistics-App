package com.ovasta.logisticsapp.presentation.home.presentation

import com.ovasta.logisticsapp.base.exception.ComposeUIException
import org.jetbrains.compose.resources.StringResource
import com.ovasta.logisticsapp.presentation.home.data.model.AssignedDeliveryTask
import com.ovasta.logisticsapp.presentation.home.data.model.HomeTask
import com.ovasta.logisticsapp.presentation.home.data.model.DeliveryTask
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier

data class HomeViewState(
    val userName: String = "",
    val appTasks: List<HomeTask> = emptyList(),
    val waitingDeliveryTasks: List<DeliveryTask> = emptyList(),
    val assignedDeliveryTasks: List<AssignedDeliveryTask> = emptyList(),
    val currentAlertTask: DeliveryTask? = null,
    val alertQueue: List<DeliveryTask> = emptyList(),
    val bottomSheetMinimized: Boolean = false,
    val error: ComposeUIException? = null,
    val showToastMessage: StringResource? = null,
    val isTracking: Boolean = false,
    /** From the logged-in user; null until read. Outsource agents don't see the partner statistics. */
    val isOutsource: Boolean? = null,
    /** Message about the courier's wallet from `home`, shown above the orders; null for none. */
    val walletWarning: String? = null,
    /** Internal couriers: withdrawals are blocked until support lifts it. */
    val isSuspended: Boolean = false,
    /** Internal couriers' level, shown as a badge; null until loaded and for outsource agents. */
    val tier: CourierTier? = null,
    val isTasksLoading: Boolean = true,
    val isAvailableTasksLoading: Boolean = true,
    val isLocationConsentDialogVisible: Boolean = false,
    /** Tapped order with no `received_at` yet; shows the "view order details?" confirmation. */
    val orderToStart: HomeTask? = null
)