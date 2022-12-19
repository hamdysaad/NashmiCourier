package com.mnasat.nashmi.courier.data.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class CourierWaitingTimeResponse(
    @SerializedName("response")
    val response: List<Response?>? = null
) : AppBaseResponse()


data class Response(
    @SerializedName("generalType") val generalType: String?,
    @SerializedName("id") val id: String?,
    @SerializedName("nameAr") val nameAr: String?,
    @SerializedName("nameEn") val nameEn: String?,
    @SerializedName("isActive") val isActive: Boolean?
)
