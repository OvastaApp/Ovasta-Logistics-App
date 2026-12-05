package com.ovasta.logisticsapp.base.services

import com.ovasta.logisticsapp.presentation.myWork.data.CourierStatusRepository
import com.ovasta.logisticsapp.presentation.myWork.data.IMyWorkRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Tells the backend the courier's app is alive while they're online. */
fun interface OnlineHeartbeat {
    /** Pings until cancelled. */
    suspend fun run()
}

/**
 * `POST heartbeat` right away and then every [INTERVAL_MILLIS], for an internal courier only. It
 * runs alongside [LocationTracker], which runs exactly while the courier is online, so it starts
 * and stops with the online toggle and keeps going in the background.
 *
 * The backend flags a courier silent for 5 minutes as possibly gone and files a violation for an
 * admin to review after 15 (both admin-configurable); an approved break pauses that check. One
 * failed ping is only skipped: the next one comes a minute later, well inside those limits.
 * Outsource couriers aren't checked, so they never ping.
 */
class CourierHeartbeat(
    private val myWorkRepository: IMyWorkRepository,
    private val courierStatusRepository: CourierStatusRepository,
) : OnlineHeartbeat {

    override suspend fun run() {
        while (true) {
            if (courierStatusRepository.loadSavedOutsourceFlag() == false) {
                try {
                    myWorkRepository.sendHeartbeat()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Offline or a server error: the next ping tries again
                }
            }
            delay(INTERVAL_MILLIS)
        }
    }

    companion object {
        // The backend's check doesn't define one; it warns after 5 silent minutes
        const val INTERVAL_MILLIS = 60_000L
    }
}
