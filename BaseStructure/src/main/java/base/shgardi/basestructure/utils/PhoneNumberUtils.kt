package base.shgardi.basestructure.utils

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

fun checkSARegex(phoneNumber: String?): Boolean {
    return phoneNumber?.matches(Regex("^(009665|9665|\\+9665|05|5)(5|0|3|6|4|9|1|8|7)([0-9]{7})\$")) == true

}