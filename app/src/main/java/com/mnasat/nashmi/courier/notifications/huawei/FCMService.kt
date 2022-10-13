package com.mnasat.nashmi.courier.notifications.huawei

import android.annotation.SuppressLint
import base.shgardi.basestructure.huawei.push_notification.toShgardiRemoteMessage
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject


@SuppressLint("MissingFirebaseInstanceTokenRefresh")
@AndroidEntryPoint
class FCMService : FirebaseMessagingService() {

    @Inject
    lateinit var notificationHandler: MyCustomNotificationHandler

    @SuppressLint("CheckResult")
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Timber.e("onMessageReceived = %s", remoteMessage.data.toString())
        Timber.e("onMessageReceived FCM = %s", remoteMessage.notification)
        Timber.e("onMessageReceived FCM = %s", remoteMessage.notification.toString())
        Timber.e("onMessageReceived FCM = %s", Gson().toJson(remoteMessage.notification))
        notificationHandler.handleNotification(
            applicationContext,
            remoteMessage.toShgardiRemoteMessage()
        )
    }

}

