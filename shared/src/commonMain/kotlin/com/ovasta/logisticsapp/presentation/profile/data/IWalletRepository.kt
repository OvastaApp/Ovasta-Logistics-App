package com.ovasta.logisticsapp.presentation.profile.data

import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest

interface IWalletRepository {
    suspend fun getWalletTransactions(page: Int): PaginatedData<WalletTransaction>

    suspend fun getTopUpRequests(page: Int): PaginatedData<TopUpRequest>

    suspend fun createTopUpRequest(amount: Double, proof: ByteArray)

    suspend fun getWallet(): WalletSummary

    suspend fun withdraw(amount: Double)

    suspend fun getWithdrawals(page: Int): PaginatedData<WithdrawalRequest>
}
