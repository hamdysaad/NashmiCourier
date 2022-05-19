package com.mnasat.nashmi.courier.data.datasource.remote.orders.di

import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object OrdersDataSourceDiModule  {

    @Provides
    @Singleton
    fun provideOrdersRemoteDataSource(apiServices : ApiServices) = OrdersRemoteDataSource(apiServices)


}