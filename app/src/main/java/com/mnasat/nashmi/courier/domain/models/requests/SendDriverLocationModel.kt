package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SendDriverLocationModel(
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null,

    @SerializedName("location")
    @Expose
    var location: LocationLatLng? = null

)