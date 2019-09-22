package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction

data class DayData(
    val amount: Double,
    val createdAt: String,
    val description: String,
    val orderId: Any,
    val paymentId: Any,
    val transactionNumber: String,
    val transactionType: String,
    val transactionTypeId: Int
)