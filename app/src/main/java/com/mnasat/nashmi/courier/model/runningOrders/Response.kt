package com.mnasat.nashmi.courier.model.runningOrders

import java.io.Serializable

data class Response (
    val createdAt: String,
    val dropOffLocation: DropOffLocation,
    val dropOff_Details: String,
    val finalTotal: Double,
    val id: String,
    val name: String,
    val orderNumber: String,
    val orderStatus: Int,
    val orderType: Int,
    val paymentType: Int,
    val pickupLocation: PickupLocation,
    val pickup_Details: String,
    val profileImageURL: String
): Serializable