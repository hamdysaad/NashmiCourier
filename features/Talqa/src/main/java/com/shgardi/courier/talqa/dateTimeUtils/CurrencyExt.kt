package com.shgardi.courier.talqa.dateTimeUtils

import java.util.Locale

fun Double.toDecimalPoints(locale: Locale = Locale.ENGLISH, decimalPoints: Int = 2): String {
    return String.format(
        locale,
        "%.${decimalPoints}f",
        this
    )
}