package com.mnasat.nashmi.courier.data.repositories.orders.di

import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepositoryImpl
import com.shgardi.socket.SocketService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object OrdersRepositoriesDiModule {

    @Provides
    @Singleton
    fun provideOrderRepo(
        dataSource: OrdersRemoteDataSource,
        apiServices: ApiServices,
        socketService: SocketService
    ): OrdersRepository = OrdersRepositoryImpl(dataSource , apiServices , socketService )


}