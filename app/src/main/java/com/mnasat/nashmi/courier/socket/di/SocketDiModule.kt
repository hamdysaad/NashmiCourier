package com.mnasat.nashmi.courier.socket.di

import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SocketDiModule {

    @Provides
    @Singleton
    fun provideCourierSignalRService(app: NashmiApplication) : CourierSignalRService = app.getCourierSocket()

    @Provides
    @Singleton
    fun provideCourierSocket(app: NashmiApplication) : CourierSocket = app.getCourierSocketInstance()

}