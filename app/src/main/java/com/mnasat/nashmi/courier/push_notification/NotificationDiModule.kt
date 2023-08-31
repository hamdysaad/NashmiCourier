package com.mnasat.nashmi.courier.push_notification

import com.mnasat.nashmi.courier.presentation.premiumProgram.single.ProgramNotificationPusher
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier

@Module
@InstallIn(SingletonComponent::class)
object NotificationDiModule {

    @Reusable
    @Provides
    @ProgramNP
    fun programNotificationHandler(): NotificationPusher{
        return ProgramNotificationPusher()
    }

}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProgramNP