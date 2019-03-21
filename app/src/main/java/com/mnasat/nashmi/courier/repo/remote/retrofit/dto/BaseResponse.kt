package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

import com.google.gson.annotations.SerializedName

open class BaseResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: String = ""

    @SerializedName("access_token")
    val accessToken: String = ""
}