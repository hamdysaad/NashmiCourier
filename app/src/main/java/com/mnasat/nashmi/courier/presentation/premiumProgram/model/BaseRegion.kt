package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import android.content.Context
import com.mnasat.nashmi.courier.presentation.utiles.ARABIC_SAUDIA
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

abstract class BaseRegion(
    val id: Int? = 0,
    val name: Name? = Name(),
) {
    abstract val titleRes: Int

}

data class Name(
    val ar: String = "",
    val en: String = ""
) {
    fun getLocalizedName(): String {
        return if (getAppLanguage() == ARABIC_SAUDIA) ar else en
    }
}