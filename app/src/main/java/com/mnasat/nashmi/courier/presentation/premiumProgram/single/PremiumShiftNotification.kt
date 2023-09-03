package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.push_notification.NotificationPusher


open class PremiumShiftNotification {

    private var nextShift: RunningShift? = null
    private var notificationPusher: NotificationPusher = ProgramNotificationPusher()

    fun withShift(shift: RunningShift): PremiumShiftNotification {
        nextShift = shift
        return this
    }

    fun withNotificationPusher(notificationPusher: NotificationPusher): PremiumShiftNotification {
        this.notificationPusher = notificationPusher
        return this
    }

    fun push() {
        nextShift ?: return

        notificationPusher.push(getContext(), getTitle(), getBody())

    }

    open fun getTitle() = getContext().getString(R.string.premium_program)

    protected fun getContext() = NashmiApplication.context

    open fun getBody() =
        getContext().getString(R.string.there_is_an_upcoming_shift)
            .plus(" ")
            .plus(nextShift?.timeFrom).plus(" ")
            .plus(getContext().getString(R.string.till)).plus(" ")
            .plus(nextShift?.timeTo)

    companion object {
        const val CHANNEL_ID = "premiumShiftStart"
        private const val notificationId = 377353232
    }
}