package com.mnasat.nashmi.courier.data.finance.wallet.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.wallet.data_source.WalletRemoteDataSource
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse

class WalletRepositoryImpl(
    private val walletRemoteDataSource: WalletRemoteDataSource
) : WalletRepository {

    override suspend fun getTransactionHistory(
        pageIndex: Int,
        pageSize: Int
    ): Resource<TransactionHistoryResponse?> =
        walletRemoteDataSource.getWalletTransaction(pageIndex, pageSize)


}