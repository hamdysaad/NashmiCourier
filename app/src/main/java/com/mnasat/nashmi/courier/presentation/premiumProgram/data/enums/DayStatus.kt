package com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums

import com.mnasat.nashmi.courier.R
import rx.internal.operators.NotificationLite.completed

enum class DayStatus(val type: Int, val icon: Int) {
    Achieved(1, R.drawable.ic_day_achieved),
    NotAchieved(2, R.drawable.ic_day_not_achieved),
    Pending(3, R.drawable.ic_day_pending),
    UpComing(4, R.drawable.ic_day_up_coming),
    Running(5, R.drawable.ic_day_pending),
}