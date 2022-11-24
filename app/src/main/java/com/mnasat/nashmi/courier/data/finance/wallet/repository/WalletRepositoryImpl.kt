package com.mnasat.nashmi.courier.data.finance.wallet.repository

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.finance.wallet.data_source.WalletRemoteDataSource
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse

class WalletRepositoryImpl(
    private val walletRemoteDataSource: WalletRemoteDataSource
) : WalletRepository {

    override suspend fun getTransactionHistory(
        pageIndex: Int,
        pageSize: Int
    ): NetworkResource<TransactionHistoryResponse?> =
        walletRemoteDataSource.getWalletTransaction(pageIndex, pageSize)


}