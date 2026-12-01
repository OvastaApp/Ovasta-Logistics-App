package com.ovasta.logisticsapp.data.remote

import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.presentation.nav.PendingDeepLink
import com.ovasta.logisticsapp.shared.koin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * What the Swift AppDelegate hands to Kotlin about push notifications. Swift sees it as
 * `IosPush.shared`.
 */
object IosPush {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * The FCM token, from the Messaging delegate. It comes at every launch, so this also covers
     * a logged-in courier whose token was never uploaded (Android's checkAndSendFcmToken).
     */
    fun onFcmToken(token: String) {
        PushTokenBridge.token = token
        scope.launch {
            // Nothing else catches a failure on this scope, so it would end the app
            try {
                val settingsRepository = koin().get<ISettingsRepository>()
                when {
                    settingsRepository.getUseData() == null -> settingsRepository.saveFcmToken(token)
                    settingsRepository.getFcmToken() != token -> settingsRepository.updateFcmToken(token)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("IosPush: couldn't save the FCM token: $e")
            }
        }
    }

    /** A tapped notification, with its data payload's `type` and `order_id`. */
    fun onNotificationTapped(type: String?, orderId: String?) {
        PendingDeepLink.onNotificationTapped(type = type, orderId = orderId)
    }
}
