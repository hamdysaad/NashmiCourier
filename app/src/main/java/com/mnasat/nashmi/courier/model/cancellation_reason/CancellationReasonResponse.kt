package com.mnasat.nashmi.courier.model.cancellation_reason

import com.google.gson.annotations.SerializedName

class CancellationReasonResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: MutableList<CancellationReasonsModel> = mutableListOf()
}