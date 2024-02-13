package com.mnasat.nashmi.courier.data.updatelocation.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng

data class SendDriverLocationModel(

    @SerializedName("zoneId")
    @Expose
    var zoneId: Int? = null,

    @SerializedName("isInGuaranteeShift")
    @Expose
    var isInGuaranteeShift: Boolean? = null,

    @SerializedName("isInBoundingGeofencing")
    @Expose
    var isInBoundingGeofencing: Boolean? = null,

    @SerializedName("location")
    @Expose
    var location: LocationLatLng? = null,

    @SerializedName("hasAssigningOrder")
    @Expose
    var hasAssigningOrder: Boolean? = null,

    @SerializedName("isDedicatedCourier")
    @Expose
    var isDedicatedCourier: Boolean? = null,

    @SerializedName("orderLocationData")
    @Expose
    var orderLocationData: List<OrderLocationData>? = null,


    var vehicle: UpdateLocationAPIModel.Vehicle = UpdateLocationAPIModel.Vehicle(0),

    var isShippingService: Boolean = false,

    ) {
    data class OrderLocationData(

        @SerializedName("orderId")
        @Expose
        var orderId: String? = null,

        @SerializedName("buyerId")
        @Expose
        var buyerId: String? = null,

        @SerializedName("orderStatus")
        @Expose
        var orderStatus: Int? = null,

        @SerializedName("orderType")
        @Expose
        var orderType: Int? = null,

        var pickupLocation: LocationLatLng? = null,
        var dropOffLocation: LocationLatLng? = null,


        )


    fun toApiModel(saveDriverLocation: Boolean): UpdateLocationAPIModel {
        return UpdateLocationAPIModel(
            zoneId = zoneId,
            isInGuaranteeShift = isInGuaranteeShift ?: false,
            isInBoundingGeofencing = isInBoundingGeofencing ?: false,
            location = location,
            hasAssigningOrder = hasAssigningOrder ?: false,
            isDedicatedCourier = isDedicatedCourier ?: false,
            saveUpdateLocation = saveDriverLocation,
            orderLocationData = orderLocationData?.map {
                UpdateLocationAPIModel.Order(
                    orderId = it.orderId,
                    buyerId = it.buyerId,
                    orderStatus = it.orderStatus,
                    orderType = it.orderType,
                    pickUpLocation = it.pickupLocation,
                    dropOffLocation = it.dropOffLocation,
                )
            },
            isShippingService = isShippingService ,
            vehicle = vehicle
        )
    }

    fun toSocketModel(): UpdateLocationSocketModel {
        return UpdateLocationSocketModel(
            zoneId = zoneId,
            isInGuaranteeShift = isInGuaranteeShift,
            isInBoundingGeofencing = isInBoundingGeofencing,
            location = location,
            hasAssigningOrder = hasAssigningOrder,
            isDedicatedCourier = isDedicatedCourier,
            orderLocationData = orderLocationData?.map {
                UpdateLocationSocketModel.Order(
                    orderId = it.orderId,
                    buyerId = it.buyerId,
                    orderStatus = it.orderStatus,
                    orderType = it.orderType
                )
            },
        )
    }


}

