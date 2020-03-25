package com.mnasat.nashmi.courier.model.compensation.myOrdersToday

data class MyOrdersTodayResponse(
    val message: String,
    val response: List<Response>,
    val status: String
)