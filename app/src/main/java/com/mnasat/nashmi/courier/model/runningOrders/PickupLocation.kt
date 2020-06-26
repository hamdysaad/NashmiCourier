package com.mnasat.nashmi.courier.model.runningOrders

import java.io.Serializable

data class PickupLocation(
    val latitude: Double,
    val longitude: Double
) : Serializable