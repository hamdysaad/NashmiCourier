package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class AcceptOrderModel : Serializable {
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    companion object {
        private const val serialVersionUID = 1758724687606079212L
    }
}