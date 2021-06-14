package com.mnasat.nashmi.courier.presentation.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class UpdateOrderStatusModel : Serializable {
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("status")
    @Expose
    var status: Int? = null

    companion object {
        private const val serialVersionUID = 2515516946624266336L
    }
}