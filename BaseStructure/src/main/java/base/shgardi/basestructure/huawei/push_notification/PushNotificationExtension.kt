package base.shgardi.basestructure.huawei.push_notification

import com.huawei.hms.push.RemoteMessage as HmsRemoteMessage
import com.google.firebase.messaging.RemoteMessage as  GmsRemoteMessage


/* Timber.e( "get Data: " + message.getData().toString() + "\n getFrom: " + message.getFrom()
                .toString() + "\n getTo: " + message.getTo()
                .toString() + "\n getMessageId: " + message.getMessageId()
                .toString() + "\n getSendTime: " + message.getSentTime()
                .toString() + "\n getDataMap: " + message.getDataOfMap()
                .toString() + "\n getMessageType: " + message.getMessageType()
                .toString() + "\n getTtl: " + message.getTtl()
                .toString() + "\n getToken: " + message.getToken())*/


fun GmsRemoteMessage.toShgardiRemoteMessage(): ShgardiRemoteMessages {


    return  ShgardiRemoteMessages(
            data = data,
            isHasNotification = notification != null,
            title = notification?.title,
            body = notification?.body,
            sound = notification?.sound,
            image = notification?.icon

    )
}



 fun HmsRemoteMessage.toShgardiRemoteMessage(): ShgardiRemoteMessages {

     return  ShgardiRemoteMessages(
             data = this.dataOfMap,
             isHasNotification = notification != null,
             title = notification?.title,
             body = notification?.body,
            sound = notification?.sound,
         image = notification?.icon

     )
}
