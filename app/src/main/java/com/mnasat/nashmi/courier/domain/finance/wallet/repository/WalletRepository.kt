package com.mnasat.nashmi.courier.domain.finance.wallet.repository

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse


interface WalletRepository {
    suspend fun getTransactionHistory(
        pageIndex: Int,
        pageSize: Int
    ): NetworkResource<TransactionHistoryResponse?>
}