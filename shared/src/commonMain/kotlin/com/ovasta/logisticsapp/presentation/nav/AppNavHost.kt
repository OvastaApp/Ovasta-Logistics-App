package com.ovasta.logisticsapp.presentation.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import com.ovasta.logisticsapp.base.Base_white
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.components.sharedComposable.Navigator
import com.ovasta.logisticsapp.base.services.LocationTrackingSwitch
import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.listener.LocalLogoutListener
import com.ovasta.logisticsapp.listener.LogoutListener
import com.ovasta.logisticsapp.presentation.auth.login.presentation.LoginScreen
import com.ovasta.logisticsapp.presentation.auth.login.presentation.LoginViewModel
import com.ovasta.logisticsapp.presentation.auth.splash.SplashScreen
import com.ovasta.logisticsapp.presentation.auth.splash.SplashViewModel
import com.ovasta.logisticsapp.presentation.home.presentation.HomeItemActions
import com.ovasta.logisticsapp.presentation.home.presentation.HomeScreen
import com.ovasta.logisticsapp.presentation.home.presentation.HomeScreenActions
import com.ovasta.logisticsapp.presentation.home.presentation.HomeViewModel
import com.ovasta.logisticsapp.presentation.home.presentation.ScreenFlashOverlay
import com.ovasta.logisticsapp.presentation.home.presentation.availableTasks.AvailableTasksScreen
import com.ovasta.logisticsapp.presentation.home.presentation.availableTasks.AvailableTasksViewModel
import com.ovasta.logisticsapp.presentation.home.presentation.components.NewDeliveryTaskBottomSheet
import com.ovasta.logisticsapp.presentation.home.presentation.components.LocationBlockedDialogHost
import com.ovasta.logisticsapp.presentation.breaks.presentation.BreakRequestsScreen
import com.ovasta.logisticsapp.presentation.breaks.presentation.BreakRequestsViewModel
import com.ovasta.logisticsapp.presentation.leave.presentation.LeaveRequestsScreen
import com.ovasta.logisticsapp.presentation.leave.presentation.LeaveRequestsViewModel
import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.myWork.presentation.MyWorkScreen
import com.ovasta.logisticsapp.presentation.myWork.presentation.MyWorkViewModel
import com.ovasta.logisticsapp.presentation.myWork.presentation.violations.ViolationsScreen
import com.ovasta.logisticsapp.presentation.myWork.presentation.violations.ViolationsViewModel
import com.ovasta.logisticsapp.presentation.orderDetails.presentation.DropOfOrderDetailsScreen
import com.ovasta.logisticsapp.presentation.orderDetails.presentation.TaskDetailsViewModel
import com.ovasta.logisticsapp.presentation.profile.presentation.ProfileScreen
import com.ovasta.logisticsapp.presentation.profile.presentation.ProfileViewModel
import com.ovasta.logisticsapp.presentation.profile.presentation.charge.ChargeScreen
import com.ovasta.logisticsapp.presentation.profile.presentation.charge.ChargeViewModel
import com.ovasta.logisticsapp.presentation.profile.presentation.wallet.WalletScreen
import com.ovasta.logisticsapp.presentation.profile.presentation.wallet.WalletViewModel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val backStack = viewModel { NavBackStackViewModel() }.backStack
    val navigator = remember(backStack) { Navigator(backStack) }
    
    // HomeViewModel at nav-level — alive once Home is reached (not on Splash/Login).
    // It and the other logged-in screens' ViewModels live in the session store, not the
    // Activity's, so logging out destroys them.
    val sessionStoreOwner = viewModel { SessionViewModelStoreOwner() }
    val isLoggedIn = backStack.any { it is Home }
    val homeViewModel: HomeViewModel? = if (isLoggedIn) {
        koinViewModel<HomeViewModel>(viewModelStoreOwner = sessionStoreOwner)
    } else null

    // On logout (Home leaves the back stack) clear the session, so the next account gets a fresh
    // HomeViewModel instead of the previous one's name, Firebase listeners and tracking state
    var wasLoggedIn by remember { mutableStateOf(false) }
    val courierStatusRepository: CourierStatusRepository = koinInject()
    LaunchedEffect(isLoggedIn) {
        if (wasLoggedIn && !isLoggedIn) {
            sessionStoreOwner.clearSession()
            courierStatusRepository.clear()
        }
        wasLoggedIn = isLoggedIn
    }

    // Observe app foreground/background to pause/resume the alert countdown timer
    if (homeViewModel != null) {
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            homeViewModel.onAppForeground()
        }
        LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
            homeViewModel.onAppBackground()
        }
    }

    val currentRoute = backStack.lastOrNull()

    // A tapped notification's screen opens on top of Home once logged in. On the login screen
    // it's dropped, so it can't open for whichever account logs in next.
    val pendingRoute by PendingDeepLink.route.collectAsState()
    LaunchedEffect(pendingRoute, isLoggedIn, currentRoute) {
        val route = pendingRoute ?: return@LaunchedEffect
        when {
            currentRoute == Login -> PendingDeepLink.consume()
            isLoggedIn -> {
                navigator.popUpTo(Home)
                PendingDeepLink.backStackFor(route).forEach { navigator.push(it) }
                PendingDeepLink.consume()
            }
        }
    }

    // Whether this courier gets My Work: the saved flag first, then `home`'s
    val courierStatus by courierStatusRepository.status.collectAsState()
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) courierStatusRepository.loadSavedOutsourceFlag()
    }
    val bottomTabs = BottomNavTab.visibleTabs(isInternalCourier = courierStatus.isInternal)

    // A 401 means the session token is no longer valid: end the session as logout does, without
    // the logout request (it would be refused too)
    val settingsRepository: ISettingsRepository = koinInject()
    val locationTrackingSwitch: LocationTrackingSwitch = koinInject()
    val scope = rememberCoroutineScope()
    val logoutListener = remember(navigator) {
        object : LogoutListener {
            override fun onUnauthorized() {
                // Several requests can fail at once; only the first one logs out
                if (backStack.none { it is Home }) return
                navigator.replaceAll(Login)
                scope.launch {
                    locationTrackingSwitch.stopLocationTracking()
                    settingsRepository.clearUserData()
                }
            }
        }
    }

    CompositionLocalProvider(LocalNavigator provides navigator, LocalLogoutListener provides logoutListener) {
        // Screens handle their own insets; white like the Material 1 Scaffold this replaced
        Scaffold(containerColor = Base_white, contentWindowInsets = WindowInsets(0), bottomBar = {
            if (BottomNavTab.isTopLevel(currentRoute)) {
                AppBottomNavigation(
                    currentRoute = currentRoute,
                    tabs = bottomTabs,
                    onTabSelected = { tab ->
                        // Home stays at the bottom of the back stack (it keeps the session
                        // alive), so other tabs are pushed on top of it and back returns to Home
                        navigator.popUpTo(Home)
                        if (tab.route != Home) navigator.push(tab.route)
                    }
                )
            }
        }) { paddingValues ->
            Box(Modifier.padding(paddingValues)) {
                NavDisplay(
                    modifier = modifier,
                    backStack = backStack,
                    onBack = { navigator.pop() },

                    entryProvider = { key ->
                        when (key) {
                            is Splash -> NavEntry(key) {
                                val viewModel: SplashViewModel = koinViewModel()
                                SplashScreen(viewModel)
                            }

                            is Login -> NavEntry(key) {
                                val viewModel: LoginViewModel = koinViewModel()
                                LoginScreen(viewModel)
                            }

                            is Home -> NavEntry(key) {
                                // Use the hoisted HomeViewModel instead of creating a new one
                                HomeScreen(homeViewModel!!)
                            }

                            is MyWork -> NavEntry(key) {
                                val viewModel: MyWorkViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                MyWorkScreen(viewModel)
                            }

                            is Violations -> NavEntry(key) {
                                val viewModel: ViolationsViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                ViolationsScreen(viewModel)
                            }

                            is LeaveRequests -> NavEntry(key) {
                                val viewModel: LeaveRequestsViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                LeaveRequestsScreen(viewModel)
                            }

                            is BreakRequests -> NavEntry(key) {
                                val viewModel: BreakRequestsViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                BreakRequestsScreen(viewModel)
                            }

                            is Profile -> NavEntry(key) {
                                val viewModel: ProfileViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                ProfileScreen(viewModel)
                            }

                            is Charge -> NavEntry(key) {
                                val viewModel: ChargeViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                ChargeScreen(viewModel)
                            }

                            is Wallet -> NavEntry(key) {
                                val viewModel: WalletViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                WalletScreen(viewModel)
                            }

                            is AvailableTasks -> NavEntry(key) {
                                val viewModel: AvailableTasksViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                AvailableTasksScreen(
                                    viewModel = viewModel,
                                    onOrderAccepted = {
                                        homeViewModel?.getAssignedDeliveryOrders()
                                    }
                                )
                            }

                            is TaskDetails -> NavEntry(key) {
                                val viewModel: TaskDetailsViewModel =
                                    koinViewModel(viewModelStoreOwner = sessionStoreOwner)
                                DropOfOrderDetailsScreen(
                                    viewModel = viewModel,
                                    taskId = key.taskId,
                                )
                            }

                            else -> NavEntry(Unit) { Text("Unknown route") }
                        }
                    }
                )
                
                // Global bottom sheet overlay — shows on ANY screen after login
                if (homeViewModel != null) {
                    val viewState by homeViewModel.viewState.collectAsState()
                    val currency by homeViewModel.currency.collectAsState()
                    val currentTask = viewState.currentAlertTask
                    
                    if (currentTask != null && !viewState.bottomSheetMinimized && viewState.isTracking) {
                        ScreenFlashOverlay()
                        NewDeliveryTaskBottomSheet(
                            task = currentTask,
                            currency = currency,
                            taskAlertTimestamps = homeViewModel.taskAlertTimestamps,
                            onAccept = { orderId ->
                                homeViewModel.onTaskItemAction(HomeItemActions.AcceptDeliveryTask(orderId))
                            },
                            onMinimize = {
                                homeViewModel.onTaskItemAction(HomeItemActions.MinimizeBottomSheet)
                            }
                        )
                    }

                    // Explains order actions refused while the location isn't tracked, on any
                    // screen after login (composed last so it shows above the new-order sheet)
                    LocationBlockedDialogHost(
                        onRestoreTracking = {
                            homeViewModel.onTasksScreenAction(HomeScreenActions.RestoreTracking)
                        }
                    )
                }
            }
        }
    }
}
@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewHomeNavigationBar() {
    AppNavHost()
}