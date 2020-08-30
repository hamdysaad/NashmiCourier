package com.mnasat.nashmi.courier.data

import com.google.gson.annotations.SerializedName

class SquareSecret{

    @SerializedName("secretKey")
    var secretKey: String = ""

    @SerializedName("secretValue")
    var secretValue: String = ""


}