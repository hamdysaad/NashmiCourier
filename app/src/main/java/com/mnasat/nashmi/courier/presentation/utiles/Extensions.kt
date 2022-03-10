package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import java.util.*

fun Double.toFloat2DigitString(): String? {

    return String.format(Locale.ENGLISH, "%.2f", this)

}

fun Int.convertDpToPixel(context: Context, dp: Int): Int {
    return (dp * context.resources.displayMetrics.density).toInt()
}