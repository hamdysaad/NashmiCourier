package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel

object ShiftStartNotification : PremiumShiftNotification() {
    var isNotificationPushed = false

    override fun getBody() = getContext().getString(R.string.there_is_an_shift_start_now)

}