package com.mnasat.nashmi.courier.presentation.utiles

import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-SA"
    }
}

fun getFlippedAppLanguage(): String{
    return when (Locale.getDefault().language) {
        "ar" -> "en-US"
        else -> "ar-SA"
    }
}