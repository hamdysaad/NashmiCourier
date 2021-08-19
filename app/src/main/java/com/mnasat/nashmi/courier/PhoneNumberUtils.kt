package com.mnasat.nashmi.courier

fun setCountryCode(currentPhoneNumber: String?): String {
    return if (currentPhoneNumber?.startsWith("+2") == true) "EG" else "SA"
}

fun setPhoneNumber(currentPhoneNumber: String?): String? {
    return try {
        if (currentPhoneNumber?.startsWith("+2") == true) currentPhoneNumber.substring(3) else currentPhoneNumber?.substring(5)
    } catch (e: Exception) {
        ""
    }
}

fun getMaxLengthOfNumber(currentPhoneNumber: String?): Int {
    return if (currentPhoneNumber?.startsWith("+2") == true) 10 else 9
}