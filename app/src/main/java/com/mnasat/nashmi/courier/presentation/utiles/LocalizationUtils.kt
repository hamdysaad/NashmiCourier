package com.mnasat.nashmi.courier.presentation.utiles

import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-SA"
    }
}