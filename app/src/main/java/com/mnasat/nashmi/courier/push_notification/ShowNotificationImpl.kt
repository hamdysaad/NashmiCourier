package com.mnasat.nashmi.courier.push_notification

import android.content.Context
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages
import com.shgardi.basecore.push_notification.ShowNotification
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

class ShowNotificationImpl(private val myCustomNotificationHandler: MyCustomNotificationHandler) :
    ShowNotification {
    override fun show(context: Context, remoteMessage: ShgardiRemoteMessages) {
        myCustomNotificationHandler.sendNotification(context, remoteMessage)
    }
}

@Module
@InstallIn(SingletonComponent::class)
class ShowNotificationModule() {
    @Provides
    @Reusable
    fun showNotification(myCustomNotificationHandler: MyCustomNotificationHandler)
            : ShowNotification = ShowNotificationImpl(myCustomNotificationHandler)
}