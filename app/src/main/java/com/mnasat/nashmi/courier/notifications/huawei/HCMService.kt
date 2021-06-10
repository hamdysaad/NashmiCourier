package com.mnasat.nashmi.courier.notifications.huawei

import android.annotation.SuppressLint
import base.shgardi.basestructure.huawei.push_notification.toShgardiRemoteMessage
import com.huawei.hms.push.HmsMessageService
import com.huawei.hms.push.RemoteMessage
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import org.koin.android.ext.android.inject
import timber.log.Timber


@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class HCMService : HmsMessageService() {

    private val notificationHandler by inject<MyCustomNotificationHandler>()

    private var tag = "FCMService"

    @SuppressLint("CheckResult")
    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        Timber.e("onMessageReceived = %s", remoteMessage.data.toString())

        notificationHandler.handleNotification(this, remoteMessage.toShgardiRemoteMessage())

    }

}

