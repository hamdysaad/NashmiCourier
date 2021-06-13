package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class GetDriverOrderStatesResponse : Serializable {
    @SerializedName("status")
    @Expose
    var status: String? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("response")
    @Expose
    var driverOrderResponse: DriverOrderResponse? = null

    companion object {
        private const val serialVersionUID = 6005405930104284947L
    }
}