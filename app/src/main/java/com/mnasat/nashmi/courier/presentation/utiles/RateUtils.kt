package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import com.mnasat.nashmi.courier.R

object RateUtils {

    fun getRateString(rate: Float, context: Context): String {
        return when (rate) {
            in 0.0..1.0 -> context.getString(R.string.bad)
            in 1.0..2.0 -> context.getString(R.string.fair)
            in 2.0..3.0 -> context.getString(R.string.good)
            in 3.0..4.0 -> context.getString(R.string.very_good)
            in 4.0..5.0 -> context.getString(R.string.excellent)
            else -> "UnDefined"
        }
    }
}