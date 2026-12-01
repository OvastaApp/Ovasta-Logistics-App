package com.ovasta.logisticsapp.presentation.breaks.data

import com.ovasta.logisticsapp.data.ApiResponse
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.remote.postJson
import com.ovasta.logisticsapp.presentation.breaks.data.model.BreakRequest
import com.ovasta.logisticsapp.presentation.breaks.data.model.NewBreakRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import kotlinx.serialization.json.JsonElement

class BreakApi(private val client: HttpClient) {

    /** One page of the courier's break requests, newest first. */
    suspend fun getBreakRequests(page: Int): ApiResponse<PaginatedData<BreakRequest>?> =
        client.get("break-requests") { parameter("page", page) }.body()

    suspend fun createBreakRequest(request: NewBreakRequest): ApiResponse<JsonElement> =
        client.postJson("break-requests", request).body()

    suspend fun cancelBreakRequest(breakId: Int): ApiResponse<JsonElement> =
        client.post("break-requests/$breakId/cancel").body()
}

interface IBreakRepository {
    suspend fun getBreakRequests(page: Int): PaginatedData<BreakRequest>

    suspend fun createBreakRequest(request: NewBreakRequest)

    suspend fun cancelBreakRequest(breakId: Int)
}

class BreakRepository(private val api: BreakApi) : IBreakRepository {

    override suspend fun getBreakRequests(page: Int): PaginatedData<BreakRequest> =
        api.getBreakRequests(page).data ?: PaginatedData()

    override suspend fun createBreakRequest(request: NewBreakRequest) {
        api.createBreakRequest(request)
    }

    override suspend fun cancelBreakRequest(breakId: Int) {
        api.cancelBreakRequest(breakId)
    }
}
