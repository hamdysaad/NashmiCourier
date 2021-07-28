package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.SerializedName

class CheckSessionRequest {
    @SerializedName("refreshToken")
    var refreshToken: String = ""
}