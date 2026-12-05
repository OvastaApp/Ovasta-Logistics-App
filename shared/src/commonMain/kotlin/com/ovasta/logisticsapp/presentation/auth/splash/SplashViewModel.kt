package com.ovasta.logisticsapp.presentation.auth.splash

import androidx.lifecycle.viewModelScope
import com.ovasta.logisticsapp.base.BaseViewModel
import com.ovasta.logisticsapp.base.ScreenDirection
import com.ovasta.logisticsapp.data.remote.PushTokenProvider
import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.presentation.nav.Home
import com.ovasta.logisticsapp.presentation.nav.Login
import io.ktor.client.plugins.logging.Logger
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * @param debugLogger the app's debug logger (Logcat tag "HttpClient" on Android); null in
 *   release builds, so the FCM token is only ever logged in debug ones
 */
class SplashViewModel(
    private val settingsRepository: ISettingsRepository,
    private val pushTokenProvider: PushTokenProvider,
    private val debugLogger: Logger? = null,
) : BaseViewModel() {

    init {
        logPushToken()
        navNextScreen()
    }

    private fun navNextScreen() {
        viewModelScope.launch {
            delay(500)

            val loggedIn = settingsRepository.getUseData()?.deliveryId != null

            if (loggedIn) {
                emitScreenDirectionEvent(ScreenDirection.Replace(Home))
            } else {
                emitScreenDirectionEvent(ScreenDirection.Replace(Login))
            }
        }
    }

    /** Logs this device's FCM token, e.g. to send it a test push. Doesn't hold up the splash. */
    private fun logPushToken() {
        val logger = debugLogger ?: return
        viewModelScope.launch {
            kotlin.runCatching { pushTokenProvider.pushToken() }
                .onSuccess { token -> logger.log("FCM token: ${token ?: "not available yet"}") }
                .onFailure { logger.log("FCM token: couldn't be read ($it)") }
        }
    }
}
