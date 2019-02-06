package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

import com.google.gson.annotations.SerializedName

class LoginResponse() {
    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: Response = Response()

    inner class Response() {
        @SerializedName("access_token")
        val access_token: String = ""

        @SerializedName("expires_in")
        val expires_in: String = ""

        @SerializedName("token_type")
        val token_type: String = ""

    }


}