package com.mnasat.nashmi.courier.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.support.v4.app.NotificationCompat
import com.mnasat.nashmi.courier.R

fun createNotification(context : Context, channelType: String, pendingIntent: PendingIntent, title: String, text: String, setAutoCancel: Boolean): Notification {
    return NotificationCompat.Builder(context, channelType)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pendingIntent)
            .setAutoCancel(setAutoCancel)
            .setSmallIcon(R.drawable.ic_map_pin)
            .setChannelId(channelType)
            .setOngoing(true)
            .build()
}


