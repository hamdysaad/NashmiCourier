package com.mnasat.nashmi.courier.data.updatelocation.models

import com.google.errorprone.annotations.Keep
import com.google.gson.annotations.Expose
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import java.io.Serializable

@Keep
data class UpdateLocationSocketModel(
    @Expose
    var zoneId: Int?,
    @Expose
    var isInGuaranteeShift: Boolean?,
    @Expose
    var isInBoundingGeofencing: Boolean?,
    @Expose
    var location: LocationLatLng?,
    @Expose
    var hasAssigningOrder: Boolean?,
    @Expose
    var isDedicatedCourier: Boolean?,
    @Expose
    var orderLocationData: List<Order>?,
) : Serializable {

    data class Order(
        @Expose
        var orderId: String?,
        @Expose
        var buyerId: String?,
        @Expose
        var orderStatus: Int?,
        @Expose
        var orderType: Int?
    )
}