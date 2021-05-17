package com.mnasat.nashmi.courier.utilis

import java.util.*

fun Double.toFloat2DigitString(): String? {

    return  String.format(Locale.ENGLISH ,  "%.2f" , this )

}