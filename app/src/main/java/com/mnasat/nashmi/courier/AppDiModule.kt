package com.mnasat.nashmi.courier

import android.content.Context
import com.example.shgardilogger.presentation.handler.SocketLogger
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.socket.BaseSocket
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppDiModule {

    @Provides
    @Singleton
    fun provideNashmiApp(@ApplicationContext app: Context): NashmiApplication =
        app as NashmiApplication


    @Provides
    @Singleton
    fun socketBaseSocket(): BaseSocket = CourierSocket.getInstance()


    @Provides
    @Singleton
    fun socketCourierSocket(): CourierSocket = CourierSocket.getInstance()
}