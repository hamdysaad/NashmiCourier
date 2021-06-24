package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName

class LoginResponse {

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