package com.mnasat.nashmi.courier.domain.models.compensation.details

data class Response(
    val compensationAttachment: List<CompensationAttachment>,
    val compensationItems: List<CompensationItem>,
    val compensationNotes: String,
    val compensationNumber: String,
    val compensationStatus: Int,
    val compensationType: Int,
    val amount: Double,
    val createdAt: String,
    val driverId: String,
    val id: String,
    val orderId: String,
    val orderNumber: String,
    val rejectedNotes: String
)