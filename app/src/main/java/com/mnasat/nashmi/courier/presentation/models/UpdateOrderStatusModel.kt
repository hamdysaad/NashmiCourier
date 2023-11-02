package com.mnasat.nashmi.courier.presentation.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class UpdateOrderStatusModel(
    @SerializedName("orderId")
    @Expose
    var orderId: String? = null,

    @SerializedName("status")
    @Expose
    var status: Int? = null
) : Serializable