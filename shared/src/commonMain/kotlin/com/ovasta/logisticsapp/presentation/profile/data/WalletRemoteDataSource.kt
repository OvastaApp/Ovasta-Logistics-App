package com.ovasta.logisticsapp.presentation.profile.data

import com.ovasta.logisticsapp.base.ext.formatDecimal
import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest

class WalletRemoteDataSource(
    private val api: WalletApi,
) : IWalletRemoteDataSource {

    override suspend fun getWalletTransactions(page: Int): PaginatedData<WalletTransaction> =
        api.getWalletTransactions(page).data ?: PaginatedData()

    override suspend fun getTopUpRequests(page: Int): PaginatedData<TopUpRequest> =
        api.getTopUpRequests(page).data ?: PaginatedData()

    override suspend fun createTopUpRequest(amount: Double, proof: ByteArray) {
        api.createTopUpRequest(amount = amount.formatDecimal(maxDecimals = 2), proof = proof)
    }

    override suspend fun getWallet(): WalletSummary = api.getWallet().data ?: WalletSummary()

    override suspend fun withdraw(amount: Double) {
        api.withdraw(WithdrawRequest(amount))
    }

    override suspend fun getWithdrawals(page: Int): PaginatedData<WithdrawalRequest> =
        api.getWithdrawals(page).data ?: PaginatedData()
}
