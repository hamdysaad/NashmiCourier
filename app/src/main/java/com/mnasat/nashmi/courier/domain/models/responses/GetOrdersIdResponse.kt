package com.mnasat.nashmi.courier.domain.models.responses

import androidx.annotation.Keep
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

@Keep
data class GetOrdersIdResponse (
    @SerializedName("status")
    @Expose
    var status: String? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("response")
    @Expose
    var response: List<OrdersIdResponse>? = null


)