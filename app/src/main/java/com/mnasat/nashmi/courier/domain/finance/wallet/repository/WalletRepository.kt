package com.mnasat.nashmi.courier.domain.finance.wallet.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse


interface WalletRepository {
    suspend fun getTransactionHistory(
        pageIndex: Int,
        pageSize: Int
    ): Resource<TransactionHistoryResponse?>
}