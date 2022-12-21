package base.shgardi.basestructure.utils

fun checkInputTextLength(txt: String): Boolean {
    return txt.length >= 6
}

fun checkInputTextIsEmpty(txt: String): Boolean {
    return txt.isNotEmpty()
}

fun checkInputPhoneLength(txt: String): Boolean {
    return txt.length in 9..11
}