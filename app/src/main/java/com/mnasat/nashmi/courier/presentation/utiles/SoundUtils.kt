package com.mnasat.nashmi.courier.presentation.utiles

import android.media.RingtoneManager
import android.net.Uri
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication


object SoundUtils {

    val uriString = "android.resource://" + NashmiApplication.instance?.packageName + "/"

    fun playSendChatMessageSound() {
        val notificationSound = Uri.parse(uriString + R.raw.send_chat_message)

        val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)
        ringTone.play()
    }

    fun playReceiveSupportMessageSound() {
        val notificationSound = Uri.parse(uriString + R.raw.support_message)

        val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)
        ringTone.play()
    }
    fun playNewOrder() {
        val notificationSound = Uri.parse(uriString + R.raw.newest_order_sound)

        val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)
        ringTone.play()
    }
    fun playReceiveChatMessageSound() {
        val notificationSound = Uri.parse(uriString + R.raw.client_courier_chat)

        val ringTone = RingtoneManager.getRingtone(NashmiApplication.instance, notificationSound)
        ringTone.play()
    }

    fun getNotificationsSound(notificationType: String): Uri? {
        when (notificationType) {
            NotificationType.PAYMENT ->
                return Uri.parse(uriString + R.raw.payment)
        }

        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }
}