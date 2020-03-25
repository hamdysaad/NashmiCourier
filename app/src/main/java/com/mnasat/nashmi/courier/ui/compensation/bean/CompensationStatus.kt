package com.mnasat.nashmi.courier.ui.compensation.bean

import android.content.Context
import com.mnasat.nashmi.courier.R

object CompensationStatus {
    const val PENDING = 1
    const val ACCEPTED = 2
    const val REJECTED = 3
}

fun Int.toText(context: Context): String {
    return when (this) {
        CompensationStatus.ACCEPTED -> context.getString(R.string.accepted)
        CompensationStatus.REJECTED -> context.getString(R.string.rejected)
        CompensationStatus.PENDING -> context.getString(R.string.pending)
        else -> context.getString(R.string.pending)
    }
}