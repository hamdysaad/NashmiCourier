package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import com.mnasat.nashmi.courier.presentation.utiles.ARABIC_SAUDIA
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage


data class Name(
    val ar: String = "",
    val en: String = ""
) {
    fun getLocalizedName(): String {
        return if (getAppLanguage() == ARABIC_SAUDIA) ar else en
    }
}