package com.mnasat.nashmi.courier

import base.shgardi.basestructure.data_layer.NotificationType
import base.shgardi.basestructure.push_notification.ShgardiRemoteMessages
import base.shgardi.basestructure.push_notification.inboxTypes
import com.mnasat.nashmi.courier.presentation.utiles.FCM_NOTIFICATION_TYPE
import com.google.firebase.messaging.RemoteMessage as GmsRemoteMessage
import com.huawei.hms.push.RemoteMessage as HmsRemoteMessage


fun GmsRemoteMessage.toShgardiRemoteMessage(): ShgardiRemoteMessages {
    return ShgardiRemoteMessages(
        data = data,
        isHasNotification = notification != null,
        title = notification?.title,
        body = notification?.body,
        sound = notification?.sound,
        image = notification?.icon
    )
}

fun HmsRemoteMessage.toShgardiRemoteMessage(): ShgardiRemoteMessages {

    return ShgardiRemoteMessages(
        data = this.dataOfMap,
        isHasNotification = notification != null,
        title = notification?.title,
        body = notification?.body,
        sound = notification?.sound,
        image = notification?.icon
    )
}

fun ShgardiRemoteMessages.getNotificationType(): NotificationType {
    return if (data[FCM_NOTIFICATION_TYPE] in inboxTypes) NotificationType.INBOX
    else NotificationType.NOTIFICATION
}

