package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName

data class Name(
    @SerializedName("ar")
    var ar: String?,
    @SerializedName("en")
    var en: String?
)