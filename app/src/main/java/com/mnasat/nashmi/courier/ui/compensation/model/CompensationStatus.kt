package com.mnasat.nashmi.courier.ui.compensation.model

import android.content.Context
import com.mnasat.nashmi.courier.R

enum class CompensationStatus {
    ACCEPTED, REJECTED, PENDING
}

fun CompensationStatus.toText(context: Context): String {
    return when (this) {
        CompensationStatus.ACCEPTED -> context.getString(R.string.accepted)
        CompensationStatus.REJECTED -> context.getString(R.string.rejected)
        CompensationStatus.PENDING -> context.getString(R.string.pending)
    }
}