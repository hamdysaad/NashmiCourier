package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler

class TalqaNotification(
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler
): NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        talqaRunningShiftHandler.loadTalqaRunningShift()
        sendNotification(NashmiApplication.context , remoteMessage)
    }
}