package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.models.DropOffLocation

class OrdersPerDayResponse (
    @SerializedName("id")
    @Expose
    var id: String? = null,

    @SerializedName("orderNumber")
    @Expose
    var orderNumber: String? = null,

    @SerializedName("orderStatusValue")
    @Expose
    var orderStatusValue: String? = null,

    @SerializedName("orderStatus")
    @Expose
    var orderStatus: Int? = null,

    @SerializedName("price")
    @Expose
    var price: Double? = null,

    @SerializedName("deliveryFee")
    @Expose
    var deliveryFee: Double? = null,

    @SerializedName("pickupLocation")
    @Expose
    var pickupLocation: PickupLocation? = null,

    @SerializedName("dropOffLocation")
    @Expose
    var dropOffLocation: DropOffLocation? = null,

    @SerializedName("pickupLocationDetails")
    @Expose
    var pickupLocationDetails: String? = null,

    @SerializedName("dropOffLocationDetails")
    @Expose
    var dropOffLocationDetails: String? = null

)