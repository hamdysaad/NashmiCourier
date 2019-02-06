package com.mnasat.nashmi.courier.utilis

import java.util.*

fun getAppLanguage(): String {
    return when (Locale.getDefault().language) {
        "en" -> "en-US"
        else -> "ar-EG"
    }
}