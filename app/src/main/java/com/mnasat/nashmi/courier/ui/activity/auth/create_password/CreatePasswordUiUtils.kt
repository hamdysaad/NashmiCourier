package com.mnasat.nashmi.courier.ui.activity.auth.create_password

fun checkInputTextLength(txt: String): Boolean{
    return txt.length >=6
}

fun checkInputTextIsEmpty(txt: String): Boolean{
    return txt.isNotEmpty()
}