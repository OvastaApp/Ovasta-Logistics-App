package com.ovasta.logisticsapp.presentation.leave.data

import com.ovasta.logisticsapp.data.ApiResponse
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.remote.postJson
import com.ovasta.logisticsapp.presentation.leave.data.model.LeaveRequest
import com.ovasta.logisticsapp.presentation.leave.data.model.NewLeaveRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import kotlinx.serialization.json.JsonElement

class LeaveApi(private val client: HttpClient) {

    /** One page of the courier's leave requests, newest first. */
    suspend fun getLeaveRequests(page: Int): ApiResponse<PaginatedData<LeaveRequest>?> =
        client.get("leave-requests") { parameter("page", page) }.body()

    suspend fun createLeaveRequest(request: NewLeaveRequest): ApiResponse<JsonElement> =
        client.postJson("leave-requests", request).body()

    suspend fun cancelLeaveRequest(leaveId: Int): ApiResponse<JsonElement> =
        client.post("leave-requests/$leaveId/cancel").body()
}

interface ILeaveRepository {
    suspend fun getLeaveRequests(page: Int): PaginatedData<LeaveRequest>

    suspend fun createLeaveRequest(request: NewLeaveRequest)

    suspend fun cancelLeaveRequest(leaveId: Int)
}

class LeaveRepository(private val api: LeaveApi) : ILeaveRepository {

    override suspend fun getLeaveRequests(page: Int): PaginatedData<LeaveRequest> =
        api.getLeaveRequests(page).data ?: PaginatedData()

    override suspend fun createLeaveRequest(request: NewLeaveRequest) {
        api.createLeaveRequest(request)
    }

    override suspend fun cancelLeaveRequest(leaveId: Int) {
        api.cancelLeaveRequest(leaveId)
    }
}
