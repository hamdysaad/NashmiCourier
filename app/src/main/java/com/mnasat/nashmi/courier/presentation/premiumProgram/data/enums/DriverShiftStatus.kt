package com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums

import com.mnasat.nashmi.courier.R
import rx.internal.operators.NotificationLite.completed

enum class DriverShiftStatus(
    val type: Int,
    val bg_border_status: Int,
    val bg_top_status: Int,
    val nameStatus: Int
) {
    Approved(
        1,
        R.drawable.bg_border_rounded_status_approved,
        R.drawable.bg_rounded_top_status_approved,
        R.string.active_2
    ),
    Reject(
        2,
        R.drawable.bg_border_rounded_status_rejected,
        R.drawable.bg_rounded_top_status_rejected,
        R.string.rejected
    ),
    Pending(
        3,
        R.drawable.bg_border_rounded_status_pending,
        R.drawable.bg_rounded_top_status_pending,
        R.string.pending
    ),
    Blocked(
        4,
        R.drawable.bg_border_rounded_status_rejected,
        R.drawable.bg_rounded_top_status_rejected,
        R.string.blocked
    ),
    Completed(
        5,
        R.drawable.bg_border_rounded_status_copmpleted,
        R.drawable.bg_rounded_top_status_completed,
        R.string.completed
    ),
    Suspend(
        6,
        R.drawable.bg_border_rounded_status_rejected,
        R.drawable.bg_rounded_top_status_rejected,
        R.string.suspended_shift
    )
}