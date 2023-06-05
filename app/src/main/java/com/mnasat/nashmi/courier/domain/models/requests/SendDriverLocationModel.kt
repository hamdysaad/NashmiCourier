package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SendDriverLocationModel(

    //TODO should be deleted
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null,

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
    var orderLocationData: List<OrderLocationData>? = null

) {
    data class OrderLocationData(

        @SerializedName("orderId")
        @Expose
        var orderId: String? = null,

        @SerializedName("buyerId")
        @Expose
        var buyerId: String? = null,

        )
}

