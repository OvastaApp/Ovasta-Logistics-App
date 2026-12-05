package com.ovasta.logisticsapp.presentation.profile.data

import com.ovasta.logisticsapp.data.ApiResponse
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.data.remote.postJpeg
import com.ovasta.logisticsapp.data.remote.postJson
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.json.JsonElement

class WalletApi(private val client: HttpClient) {

    /** Returns one page of the wallet's transactions, newest first. */
    suspend fun getWalletTransactions(page: Int): ApiResponse<PaginatedData<WalletTransaction>?> =
        client.get("wallet/transactions") { parameter("page", page) }.body()

    /** The wallet's balances; internal couriers withdraw from the available one. */
    suspend fun getWallet(): ApiResponse<WalletSummary?> = client.get("wallet").body()

    suspend fun withdraw(request: WithdrawRequest): ApiResponse<JsonElement> =
        client.postJson("wallet/withdraw", request).body()

    /** Returns one page of the courier's withdrawal requests, newest first. */
    suspend fun getWithdrawals(page: Int): ApiResponse<PaginatedData<WithdrawalRequest>?> =
        client.get("wallet/withdrawals") { parameter("page", page) }.body()

    /** Returns one page of the agent's top-up requests, newest first. */
    suspend fun getTopUpRequests(page: Int): ApiResponse<PaginatedData<TopUpRequest>?> =
        client.get("topup-requests") { parameter("page", page) }.body()

    /** Asks for [amount] to be added to the wallet, with a JPEG of the transfer as [proof]. */
    suspend fun createTopUpRequest(amount: String, proof: ByteArray): ApiResponse<JsonElement> =
        client.postJpeg("topup-requests", "proof", "proof.jpg", proof, fields = mapOf("amount" to amount)).body()
}
