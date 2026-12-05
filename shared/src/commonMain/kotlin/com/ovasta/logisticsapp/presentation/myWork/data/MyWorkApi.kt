package com.ovasta.logisticsapp.presentation.myWork.data

import com.ovasta.logisticsapp.data.ApiResponse
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.remote.postJson
import com.ovasta.logisticsapp.presentation.myWork.data.model.AppealRequest
import com.ovasta.logisticsapp.presentation.myWork.data.model.CourierTier
import com.ovasta.logisticsapp.presentation.myWork.data.model.Violation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import kotlinx.serialization.json.JsonElement

/** The internal courier's tier, violations and heartbeat. */
class MyWorkApi(private val client: HttpClient) {

    /** Tells the backend the app is alive; no body. */
    suspend fun sendHeartbeat(): ApiResponse<JsonElement> = client.post("heartbeat").body()

    suspend fun getTier(): ApiResponse<CourierTier?> = client.get("tier").body()

    /** One page of the courier's violations, newest first. */
    suspend fun getViolations(page: Int, perPage: Int): ApiResponse<PaginatedData<Violation>?> =
        client.get("violations") {
            parameter("page", page)
            parameter("per_page", perPage)
        }.body()

    suspend fun appealViolation(violationId: Int, request: AppealRequest): ApiResponse<JsonElement> =
        client.postJson("violations/$violationId/appeal", request).body()
}

interface IMyWorkRepository {
    suspend fun sendHeartbeat()

    suspend fun getTier(): CourierTier

    suspend fun getViolations(page: Int): PaginatedData<Violation>

    suspend fun appealViolation(violationId: Int, note: String)
}

class MyWorkRepository(private val api: MyWorkApi) : IMyWorkRepository {

    override suspend fun sendHeartbeat() {
        api.sendHeartbeat()
    }

    override suspend fun getTier(): CourierTier = api.getTier().data ?: CourierTier()

    override suspend fun getViolations(page: Int): PaginatedData<Violation> =
        api.getViolations(page = page, perPage = VIOLATIONS_PAGE_SIZE).data ?: PaginatedData()

    override suspend fun appealViolation(violationId: Int, note: String) {
        api.appealViolation(violationId, AppealRequest(courierNote = note))
    }

    private companion object {
        const val VIOLATIONS_PAGE_SIZE = 20
    }
}
