package com.ovasta.logisticsapp.presentation.profile.presentation

import com.ovasta.logisticsapp.base.local.AppLanguage

data class ProfileViewState(
    val agentName: String = "",
    val phoneNumber: String = "",
    /**
     * Outsource agents get the Charge and Wallet pages, internal couriers Leave requests. Null
     * until read, so neither shows for the wrong courier meanwhile.
     */
    val isOutsource: Boolean? = null,
    val language: AppLanguage = AppLanguage.Arabic,
)
