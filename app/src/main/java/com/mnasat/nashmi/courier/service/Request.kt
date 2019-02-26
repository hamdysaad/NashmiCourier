package com.mnasat.nashmi.courier.service

import com.google.gson.annotations.SerializedName

class Request  {

    @SerializedName("status")
    var status: String = ""

    @SerializedName("message")
    var message: String = ""
}