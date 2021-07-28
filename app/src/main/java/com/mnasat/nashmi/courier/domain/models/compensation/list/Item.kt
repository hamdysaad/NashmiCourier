package com.mnasat.nashmi.courier.domain.models.compensation.list

data class Item(
    val compensationNotes: String,
    val compensationNumber: String,
    val createdAt: String,
    val compensationStatus: Int,
    val compensationType: Int,
    val driverId: String,
    val id: String,
    val orderId: String,
    val orderNumber: String
)