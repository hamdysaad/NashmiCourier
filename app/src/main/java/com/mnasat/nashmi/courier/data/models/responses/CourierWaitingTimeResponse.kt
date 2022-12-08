package com.mnasat.nashmi.courier.data.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class CourierWaitingTimeResponse : AppBaseResponse() {
    @SerializedName("response")
    val response: List<Response?>? = null
}

class Response(
    @SerializedName("generalType") val generalType: Int?,
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?
)
