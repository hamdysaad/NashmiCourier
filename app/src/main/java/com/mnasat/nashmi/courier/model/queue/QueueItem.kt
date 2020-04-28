package com.mnasat.nashmi.courier.model.queue

data class QueueItem(
        var deliveryFee: Double = 0.0,
        var deliveryFeeAfterDiscount: Double = 0.0,
        var distance: Double = 0.0,
        var extraFee: Double = 0.0,
        var extraStoreFee: Double = 0.0,
        var id: String = "",
        var orderType: Int = 0,
        var pickupLocation: PickupLocation = PickupLocation(),
        var pickupLocationDetails: String = ""
)

data class PickupLocation(
        var latitude: Double = 0.0,
        var longitude: Double = 0.0
)