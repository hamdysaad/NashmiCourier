package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class OrdersIdResponse (
    @SerializedName("id")
    @Expose
    var id: String? = null,

    @SerializedName("orderNumber")
    @Expose
    var orderNumber: String? = null

)