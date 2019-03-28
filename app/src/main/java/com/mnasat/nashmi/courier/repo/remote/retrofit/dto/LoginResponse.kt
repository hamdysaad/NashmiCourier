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
        var access_token: String = ""

        @SerializedName("refreshToken")
        var refreshToken: String = ""

        @SerializedName("isActivated")
        var isActivated: Boolean = false

        @SerializedName("expires_in")
        var expires_in: String = ""

        @SerializedName("token_type")
        var token_type: String = ""

        @SerializedName("isComplete")
        var isComplete: Boolean = false

    }


}