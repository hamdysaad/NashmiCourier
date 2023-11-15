package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class PremiumShiftsNotification(private val runningShiftSingle: RunningShiftSingle): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        sendNotification(context, remoteMessage, false)
        runningShiftSingle.loadActiveShifts()
    }
}