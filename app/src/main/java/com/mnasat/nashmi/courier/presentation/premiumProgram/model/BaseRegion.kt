package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import com.mnasat.nashmi.courier.presentation.utiles.ARABIC_SAUDIA
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

open class BaseRegion(
    val id: Int? = 0,
    val name: Name? = Name()
) {
    companion object {
        fun getList(): MutableList<BaseRegion> {
            val regions = mutableListOf<BaseRegion>()
            repeat(10)
            {
                regions.add(BaseRegion(1, Name("area", "منطقة")))
            }
            return regions
        }
    }
}


data class Name(
    val ar: String = "",
    val en: String = ""
) {
    fun getLocalizedName(): String {
        return if (getAppLanguage() == ARABIC_SAUDIA) ar else en
    }
}