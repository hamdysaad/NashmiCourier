package com.mnasat.nashmi.courier.data.repositories.repositries.di

import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepositoryImpl
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderProcessRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object RepositoriesDiModule  {

    @Provides
    @Singleton
    fun provideOrderProcessRepo()  = OrderProcessRepo()


}