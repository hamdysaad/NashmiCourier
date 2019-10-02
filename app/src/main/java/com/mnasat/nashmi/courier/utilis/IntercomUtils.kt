package com.mnasat.nashmi.courier.utilis

import android.app.PendingIntent
import android.content.Intent
import android.graphics.Color
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.messaging.RemoteMessage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.APICaller.context
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.utilis.NotificationType.INTERCOM_NOTIFICATION
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.identity.Registration

fun registerIntercomUser(userId : String){
    val registration = Registration.create().withUserId(userId)
    Intercom.client().registerIdentifiedUser(registration)
}

fun logoutFromIntercom() {
    Intercom.client().logout()
}


fun showIntercomNotification(remoteMessage: RemoteMessage) {
    val context = NashmiApplication.instance
    val intent = Intent("android.intent.action.MAIN_ACTIVITY")
    intent.putExtra("notificationType", INTERCOM_NOTIFICATION)

    FastSave.getInstance().getString(NOTIFICATION_TYPE, INTERCOM_NOTIFICATION)
    val builder = NotificationCompat.Builder(context!!, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(remoteMessage.data["intercom_push_type"])
            .setContentText(remoteMessage.data["body"])
            .setAutoCancel(true)
            .setLights(Color.RED, 1000, 1000)
            .setVibrate(longArrayOf(0, 400, 250, 400))
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setContentIntent(PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_ONE_SHOT))


    with(NotificationManagerCompat.from(context)) {
        notify(System.currentTimeMillis().toInt(), builder.build())
    }
}