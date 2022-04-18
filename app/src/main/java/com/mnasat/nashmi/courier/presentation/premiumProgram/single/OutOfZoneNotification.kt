package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel

object OutOfZoneNotification : PremiumShiftNotification() {
    var isNotificationPushed = false

    override fun getBody() = getContext().getString(R.string.out_of_zone_notification)

    fun check(requestParam: SendDriverLocationModel) {
        if (requestParam.isInGuaranteeShift == null || requestParam.isInGuaranteeShift == false)
            return

        if (requestParam.isInBoundingGeofencing == null || requestParam.isInBoundingGeofencing == true)
            return

        RunningShiftSingle.runningShiftLD.value?.let {
            if (isNotificationPushed)
                return

            withShift(it).push()
            isNotificationPushed = true
        }
    }
}