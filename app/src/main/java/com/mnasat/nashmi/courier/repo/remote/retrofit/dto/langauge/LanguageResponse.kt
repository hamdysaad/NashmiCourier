package com.mnasat.nashmi.courier.repo.remote.retrofit.dto.langauge

import com.google.gson.annotations.SerializedName

class LanguageResponse {


    @SerializedName("status")
    var status: String = ""

    @SerializedName("message")
    var message: String = ""

    @SerializedName("response")
    var response: Response = Response()

    inner class Response()
    {
        @SerializedName("access_token")
        var accessToken: String = ""

        @SerializedName("refreshToken")
        var refreshToken: String = ""
    }

}