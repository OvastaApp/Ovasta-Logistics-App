package com.ovasta.logisticsapp.data.remote

import com.ovasta.logisticsapp.data.setting.data.ISettingsRemoteDataSource
import com.ovasta.logisticsapp.data.setting.data.SettingsApi
import com.ovasta.logisticsapp.data.setting.data.SettingsRemoteDataSource
import com.ovasta.logisticsapp.presentation.auth.login.data.LoginApi
import com.ovasta.logisticsapp.presentation.home.data.HomeApi
import com.ovasta.logisticsapp.presentation.home.data.HomeServerRemoteDataSource
import com.ovasta.logisticsapp.presentation.home.data.IHomeServerRemoteDataSource
import com.ovasta.logisticsapp.presentation.breaks.data.BreakApi
import com.ovasta.logisticsapp.presentation.breaks.data.BreakRepository
import com.ovasta.logisticsapp.presentation.breaks.data.IBreakRepository
import com.ovasta.logisticsapp.presentation.leave.data.ILeaveRepository
import com.ovasta.logisticsapp.presentation.leave.data.LeaveApi
import com.ovasta.logisticsapp.presentation.leave.data.LeaveRepository
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.myWork.data.IMyWorkRepository
import com.ovasta.logisticsapp.presentation.myWork.data.MyWorkApi
import com.ovasta.logisticsapp.presentation.myWork.data.MyWorkRepository
import com.ovasta.logisticsapp.presentation.orderDetails.data.OrderDetailsApi
import com.ovasta.logisticsapp.presentation.profile.data.IWalletRemoteDataSource
import com.ovasta.logisticsapp.presentation.profile.data.IWalletRepository
import com.ovasta.logisticsapp.presentation.profile.data.WalletApi
import com.ovasta.logisticsapp.presentation.profile.data.WalletRemoteDataSource
import com.ovasta.logisticsapp.presentation.profile.data.WalletRepository
import org.koin.dsl.module

/**
 * The backend client, its APIs and the remote data sources built only on them.
 * The app must also provide an HttpClientEngine, NetworkErrorMessages, an AccessTokenProvider
 * and, for debug builds, a Ktor Logger.
 */
val networkModule = module {
    single { createHttpClient(get(), get(), get(), getOrNull()) }

    single { LoginApi(get()) }
    single { HomeApi(get()) }
    single { OrderDetailsApi(get()) }
    single { WalletApi(get()) }
    single { SettingsApi(get()) }

    single<IHomeServerRemoteDataSource> { HomeServerRemoteDataSource(get()) }
    single<ISettingsRemoteDataSource> { SettingsRemoteDataSource(get()) }
    single<IWalletRemoteDataSource> { WalletRemoteDataSource(get()) }
    single<IWalletRepository> { WalletRepository(get()) }

    single { MyWorkApi(get()) }
    single { LeaveApi(get()) }
    single { BreakApi(get()) }
    single<IBreakRepository> { BreakRepository(get()) }
    single<IMyWorkRepository> { MyWorkRepository(get()) }
    single<ILeaveRepository> { LeaveRepository(get()) }
    // Shared by Home, My Work and the wallet; cleared on logout
    single { CourierStatusRepository(get(), get(), get(), get()) }
}
