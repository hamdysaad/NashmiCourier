package com.mnasat.nashmi.courier.repo.remote.retrofit.dto

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.Store

class HomeResponse {
    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: List<Store> = mutableListOf()


}