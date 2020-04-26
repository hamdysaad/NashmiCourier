package com.mnasat.nashmi.courier.model.runningOrders

data class RunningOrdersResponse(
    val message: String,
    val response: List<Response>,
    val status: String
)