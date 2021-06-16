package com.mnasat.nashmi.courier.domain.models.responses

data class GetOrdersHitMapResponse(
    val message: String,
    val ordersHitMapResponse: List<OrdersHitMapResponse>?,
    val status: String
)