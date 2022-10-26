package com.mnasat.nashmi.courier.data.finance.wallet.data_source

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {

    suspend fun getWalletTransaction(
        pageIndex: Int,
        pageSize: Int
    ): Resource<TransactionHistoryResponse?> =
        remoteDataLayerOf { apiServices.getWalletTransaction(pageIndex, pageSize) }.run()


}
