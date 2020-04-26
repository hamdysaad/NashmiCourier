package com.mnasat.nashmi.courier.model.ordersHitMap

data class OrdersHitMapResponse(
    val message: String,
    val response: List<Response>?,
    val status: String
)