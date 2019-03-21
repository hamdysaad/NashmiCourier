package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

import com.google.gson.annotations.SerializedName

class LoginResponse() {
    @SerializedName("status")
    var status: String = ""

    @SerializedName("message")
    var message: String = ""



    @SerializedName("response")
    var response: Response = Response()

    inner class Response() {
        @SerializedName("access_token")
        val access_token: String = ""

        @SerializedName("expires_in")
        val expires_in: String = ""

        @SerializedName("token_type")
        val token_type: String = ""

        @SerializedName("isComplete")
        var isComplete: Boolean = false

    }


}