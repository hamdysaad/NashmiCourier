package com.mnasat.nashmi.courier.utilis

import java.math.BigDecimal

 fun round(d: Float, decimalPlace: Int): BigDecimal {
    var bd = BigDecimal(java.lang.Float.toString(d))
    bd = bd.setScale(decimalPlace, BigDecimal.ROUND_HALF_UP)
    return bd
}