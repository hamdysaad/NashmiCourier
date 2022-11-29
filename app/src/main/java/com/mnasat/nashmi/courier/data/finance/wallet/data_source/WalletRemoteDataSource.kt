package com.mnasat.nashmi.courier.data.finance.wallet.data_source

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {

    suspend fun getWalletTransaction(
        pageIndex: Int,
        pageSize: Int
    ): NetworkResource<TransactionHistoryResponse?> =
        remoteDataLayerOf { apiServices.getWalletTransaction(pageIndex, pageSize) }.run()


}
