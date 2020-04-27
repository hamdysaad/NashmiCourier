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

        @SerializedName("isCompleted")
        var isComplete: Boolean = false

//        //for driver activation state only
//        @SerializedName("isCompleted")
//        var isCompleted: Boolean = false

        @SerializedName("isActivated")
        var isActivated: Boolean = false

        @SerializedName("isSuspended")
        var isSuspended: Boolean = false

        @SerializedName("hasPassword")
        var hasPassword: Boolean = false

    }


}