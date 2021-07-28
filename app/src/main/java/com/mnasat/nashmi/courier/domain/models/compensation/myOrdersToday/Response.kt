package com.mnasat.nashmi.courier.domain.models.compensation.myOrdersToday

data class Response(
    val createdAt: String,
    val dropOff_Details: String,
    val finalTotal: Double,
    val id: String,
    val name: String,
    val orderNumber: String,
    val orderStatus: Int,
    val orderType: Int,
    val paymentType: Int,
    val pickup_Details: String
)