package com.mnasat.nashmi.courier.push_notification

import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import com.shgardi.basecore.push_notification.NotificationSounds
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

class NotificationSoundsImpl : NotificationSounds {

    override fun playReceiveSupportMessageSound() {
        SoundUtils.playReceiveSupportMessageSound()
    }
}


@Module
@InstallIn(SingletonComponent::class)
class NotificationSoundsModule(){

    @Provides
    @Reusable
    fun notificationSounds() : NotificationSounds= NotificationSoundsImpl()
}