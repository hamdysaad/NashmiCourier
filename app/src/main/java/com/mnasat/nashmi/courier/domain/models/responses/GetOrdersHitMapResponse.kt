package com.mnasat.nashmi.courier.domain.models.responses

data class GetOrdersHitMapResponse(
    val message: String,
    val response: List<OrdersHitMapResponse>?,
    val status: String
)