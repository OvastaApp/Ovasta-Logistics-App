package com.ovasta.logisticsapp.base.services

import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.User
import com.ovasta.logisticsapp.data.remote.NetworkErrorMessages
import com.ovasta.logisticsapp.data.remote.networkModule
import com.ovasta.logisticsapp.data.setting.InMemorySessionStore
import com.ovasta.logisticsapp.data.setting.data.ISettingsRepository
import com.ovasta.logisticsapp.data.setting.data.datastore.SessionStore
import com.ovasta.logisticsapp.data.setting.sessionModule
import com.ovasta.logisticsapp.presentation.myWork.data.IMyWorkRepository
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.presentation.myWork.data.model.Violation
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CourierHeartbeatTest {

    /** Counts heartbeats; [failNext] makes them throw. */
    private class FakeMyWorkRepository : IMyWorkRepository {
        var pings = 0
        var failNext = 0

        override suspend fun sendHeartbeat() {
            pings++
            if (failNext > 0) { failNext--; error("offline") }
        }

        override suspend fun getTier(): CourierTier = TODO()
        override suspend fun getViolations(page: Int): PaginatedData<Violation> = TODO()
        override suspend fun appealViolation(violationId: Int, note: String) = TODO()
    }

    private val koinApp = koinApplication {
        modules(
            module {
                single<HttpClientEngine> { MockEngine { respondOk() } }
                single<NetworkErrorMessages> {
                    object : NetworkErrorMessages {
                        override fun timeout() = "timeout"
                        override fun genericUnknown() = "unknown"
                    }
                }
                single<SessionStore> { InMemorySessionStore() }
            },
            networkModule,
            sessionModule
        )
    }
    private val koin = koinApp.koin

    // Koin keeps singletons on the shared module objects, so each test must drop its own
    @AfterTest
    fun tearDown() {
        koinApp.close()
    }

    private val repository = FakeMyWorkRepository()
    private val heartbeat = CourierHeartbeat(repository, koin.get())

    private suspend fun logIn(isOutsource: Boolean) {
        koin.get<ISettingsRepository>().saveUserData(User(id = 1, isOutsource = isOutsource))
    }

    /** Runs the heartbeat for [minutes] minutes of virtual time, then stops it. */
    private fun TestScope.runFor(minutes: Int) {
        val job = launch { heartbeat.run() }
        runCurrent()
        repeat(minutes) {
            advanceTimeBy(CourierHeartbeat.INTERVAL_MILLIS)
            runCurrent()
        }
        job.cancel()
    }

    @Test
    fun anInternalCourierPingsRightAwayAndThenEveryMinute() = runTest {
        logIn(isOutsource = false)
        runFor(minutes = 3)
        assertEquals(4, repository.pings)
    }

    @Test
    fun aFailedPingDoesntStopTheNextOnes() = runTest {
        logIn(isOutsource = false)
        repository.failNext = 1
        runFor(minutes = 2)
        assertEquals(3, repository.pings)
    }

    @Test
    fun anOutsourceCourierNeverPings() = runTest {
        logIn(isOutsource = true)
        runFor(minutes = 3)
        assertEquals(0, repository.pings)
    }
}
