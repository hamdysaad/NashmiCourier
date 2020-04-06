package com.mnasat.nashmi.courier.data

import com.google.gson.annotations.SerializedName

class GeneralConfig {

    @SerializedName("maxAcceptDistance")
    var maxAcceptDistance: Int = 0

    companion object {
        var instance: GeneralConfig = GeneralConfig()
    }
}