package com.mnasat.nashmi.courier.di.coin

import com.mnasat.nashmi.courier.data.orders.OrdersRemoteDataSource
import org.koin.dsl.module

val dataSourceModule = module {
    single { OrdersRemoteDataSource(get()) }

}