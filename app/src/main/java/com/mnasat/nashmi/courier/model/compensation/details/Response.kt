package com.mnasat.nashmi.courier.model.compensation.details

data class Response(
    val compensationNotes: String,
    val compensationNumber: String,
    val compensationStatus: Int,
    val compensationType: Int,
    val driverId: String,
    val id: String,
    val orderId: String,
    val orderNumber: String
)