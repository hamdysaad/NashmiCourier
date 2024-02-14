package com.mnasat.nashmi.courier.data.updatelocation.models

import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng

class UpdateLocationAPIModel(

    var zoneId: Int?,

    var isInGuaranteeShift: Boolean,

    var isInBoundingGeofencing: Boolean,

    var location: LocationLatLng?,

    var hasAssigningOrder: Boolean,

    var isDedicatedCourier: Boolean,

    var orderLocationData: List<Order>?,
    var saveUpdateLocation: Boolean = false,

    val vehicle: Vehicle,

    var isShippingService: Boolean,

    ) {

    data class Order(

        var orderId: String?,

        var buyerId: String?,

        var orderStatus: Int?,

        var orderType: Int?,

        var pickUpLocation: LocationLatLng? = null,
        var dropOffLocation: LocationLatLng? = null
    )

    data class Vehicle(
        val vehicleType: Int
    )
}