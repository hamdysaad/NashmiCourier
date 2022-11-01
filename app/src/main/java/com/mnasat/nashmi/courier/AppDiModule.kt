package com.mnasat.nashmi.courier

import android.content.Context
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import base.shgardi.basestructure.socket.BaseSocket
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.socket.CourierSocket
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
    fun socketCourierSocket(): CourierSocket = CourierSocket.getInstance ()
}