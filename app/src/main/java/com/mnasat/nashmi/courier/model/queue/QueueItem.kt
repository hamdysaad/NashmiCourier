package com.mnasat.nashmi.courier.model.queue

data class QueueItem(
    val deliveryFee: Int,
    val deliveryFeeAfterDiscount: Int,
    val distance: Double,
    val extraFee: Int,
    val extraStoreFee: Int,
    val id: String,
    val orderType: Int,
    val pickupLocationDetails: String
)