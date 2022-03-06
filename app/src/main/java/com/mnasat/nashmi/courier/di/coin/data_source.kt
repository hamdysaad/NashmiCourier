package com.mnasat.nashmi.courier.di.coin

import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.orders.OrdersRemoteDataSource
import org.koin.dsl.module

val dataSourceModule = module {
    factory { OrdersRemoteDataSource(get()) }
    factory {  FinanceLocalPreferencesDataSource(get()) }

}