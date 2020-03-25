package com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession

import com.google.gson.annotations.SerializedName

class CheckSessionRequest {
    @SerializedName("refreshToken")
    var refreshToken: String = ""
}