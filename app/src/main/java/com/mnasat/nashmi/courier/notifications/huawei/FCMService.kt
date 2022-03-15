package com.mnasat.nashmi.courier.notifications.huawei

import android.annotation.SuppressLint
import base.shgardi.basestructure.huawei.push_notification.toShgardiRemoteMessage
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.google.gson.Gson
import org.koin.android.ext.android.inject
import timber.log.Timber


@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class FCMService : FirebaseMessagingService() {
    private val notificationHandler by inject<MyCustomNotificationHandler>()

    private var tag = "FCMService"

    @SuppressLint("CheckResult")
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Timber.e("onMessageReceived = %s", remoteMessage.data.toString())
        Timber.e("onMessageReceived FCM = %s",remoteMessage.notification)
        Timber.e("onMessageReceived FCM = %s",remoteMessage.notification.toString())
        Timber.e("onMessageReceived FCM = %s", Gson().toJson(remoteMessage.notification))
        notificationHandler.handleNotification(applicationContext, remoteMessage.toShgardiRemoteMessage())
    }

}

