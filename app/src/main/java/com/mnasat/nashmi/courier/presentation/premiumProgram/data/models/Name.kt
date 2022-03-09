package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

data class Name(
    @SerializedName("ar")
    var ar: String?,
    @SerializedName("en")
    var en: String?
) {
    fun getName() = if (getAppLanguage() == "en") en else ar
}