package com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken

import com.google.gson.annotations.SerializedName

class RefreshTokenResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: Response = Response()

    inner class Response {

        @SerializedName("access_token")
        val accessToken: String = ""

        @SerializedName("refreshToken")
        val refreshToken: String = ""


    }

}