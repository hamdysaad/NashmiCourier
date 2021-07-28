package com.mnasat.nashmi.courier.presentation.models

import com.google.gson.annotations.SerializedName

class SquareSecret{

    @SerializedName("secretKey")
    var secretKey: String = ""

    @SerializedName("secretValue")
    var secretValue: String = ""


}