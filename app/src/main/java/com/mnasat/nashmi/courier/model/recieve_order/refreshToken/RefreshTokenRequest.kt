package com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken

import com.google.gson.annotations.SerializedName

class RefreshTokenRequest {

    @SerializedName("accessToken")
    var accessToken: String = ""

    @SerializedName("refreshToken")
    var refreshToken: String = ""
}