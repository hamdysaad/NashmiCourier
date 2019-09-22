package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction

data class TransactionHistoryResponse(
        val message: String,
        val response: List<Response>,
        val status: String
)