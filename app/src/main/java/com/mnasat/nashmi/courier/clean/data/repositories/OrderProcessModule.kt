package com.mnasat.nashmi.courier.clean.data.repositories

import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.remote.ApiServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OrderProcessModule {

    @Provides
    @Singleton
    fun provideOrderProcessRepo(
        apiServices: ApiServices,
        socketService: SocketService
    ): OrderProcessRepo {
        return OrderProcessRepoImpl(
            apiServices, socketService
        )
    }

}