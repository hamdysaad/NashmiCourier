package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.langauge

import com.google.gson.annotations.SerializedName

open class BaseResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: Any = ""
}