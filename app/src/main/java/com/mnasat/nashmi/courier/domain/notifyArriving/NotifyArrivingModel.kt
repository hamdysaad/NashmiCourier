package com.mnasat.nashmi.courier.domain.notifyArriving

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class NotifyArrivingModel : Serializable {
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

}