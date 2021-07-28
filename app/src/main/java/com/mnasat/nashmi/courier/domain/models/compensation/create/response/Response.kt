package com.mnasat.nashmi.courier.domain.models.compensation.create.response

data class Response(
    val compensationAttachment: List<CompensationAttachment>,
    val compensationItems: List<CompensationItem>,
    val compensationNotes: String,
    val compensationNumber: String,
    val compensationStatus: Int,
    val compensationType: Int,
    val driverId: String,
    val id: String,
    val orderId: String,
    val orderNumber: String
)