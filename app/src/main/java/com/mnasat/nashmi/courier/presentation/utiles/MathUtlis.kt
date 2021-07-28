package com.mnasat.nashmi.courier.presentation.utiles

import java.math.BigDecimal
import kotlin.math.roundToInt

fun round(d: Float, decimalPlace: Int): BigDecimal {
    var bd = BigDecimal(java.lang.Float.toString(d))
    bd = bd.setScale(decimalPlace, BigDecimal.ROUND_HALF_UP)
    return bd
}

fun Double.roundDecimal(): Double {
    return try{
        (this * 10.0).roundToInt() / 10.0
    }catch (e : Exception){
        this
    }
}