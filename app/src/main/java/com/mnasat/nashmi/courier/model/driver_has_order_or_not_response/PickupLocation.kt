package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class PickupLocation : Serializable {
    @SerializedName("latitude")
    @Expose
    var latitude: Double? = null

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = null

    companion object {
        private const val serialVersionUID = -1459641024931568216L
    }
}