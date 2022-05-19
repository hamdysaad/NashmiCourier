package com.mnasat.nashmi.courier.domain.usecases.courierprofile.di

import com.mnasat.nashmi.courier.domain.usecases.courierprofile.ReceiveIsSuspendedUseCase
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DomainProfileDiModule {

    @Provides
    fun provideReceiveIsSuspendedUseCase(courierSocket: CourierSocket) =
        ReceiveIsSuspendedUseCase(courierSocket)
}