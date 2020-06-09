package com.mnasat.nashmi.courier.model.cancellation_reason

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.model.OrderCancelReason

class CancellationReasonResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: MutableList<OrderCancelReason> = mutableListOf()
}