package com.ovasta.logisticsapp.presentation.profile.data

import com.ovasta.logisticsapp.data.PaginatedData
import com.ovasta.logisticsapp.presentation.profile.data.model.TopUpRequest
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletSummary
import com.ovasta.logisticsapp.presentation.profile.data.model.WalletTransaction
import com.ovasta.logisticsapp.presentation.profile.data.model.WithdrawalRequest

class WalletRepository(
    private val walletRemoteDataSource: IWalletRemoteDataSource,
) : IWalletRepository {
    override suspend fun getWalletTransactions(page: Int): PaginatedData<WalletTransaction> =
        walletRemoteDataSource.getWalletTransactions(page)

    override suspend fun getTopUpRequests(page: Int): PaginatedData<TopUpRequest> =
        walletRemoteDataSource.getTopUpRequests(page)

    override suspend fun createTopUpRequest(amount: Double, proof: ByteArray) =
        walletRemoteDataSource.createTopUpRequest(amount, proof)

    override suspend fun getWallet(): WalletSummary = walletRemoteDataSource.getWallet()

    override suspend fun withdraw(amount: Double) = walletRemoteDataSource.withdraw(amount)

    override suspend fun getWithdrawals(page: Int): PaginatedData<WithdrawalRequest> =
        walletRemoteDataSource.getWithdrawals(page)
}
