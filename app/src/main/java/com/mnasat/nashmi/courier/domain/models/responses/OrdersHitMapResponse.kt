package com.mnasat.nashmi.courier.domain.models.responses

data class OrdersHitMapResponse(
        val orderId: String,
        val latitude: Double,
        val longitude: Double
)