package com.mnasat.nashmi.courier.model.compensation.myOrdersToday

data class Response(
    val createdAt: String,
    val dropOff_Details: String,
    val finalTotal: Int,
    val id: String,
    val name: String,
    val orderNumber: String,
    val orderStatus: Int,
    val orderType: Int,
    val paymentType: Int,
    val pickup_Details: String
)