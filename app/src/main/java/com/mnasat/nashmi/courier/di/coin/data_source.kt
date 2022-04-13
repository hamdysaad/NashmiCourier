package com.mnasat.nashmi.courier.di.coin

import base.shgardi.basestructure.app_base.koin.io
import com.mnasat.nashmi.courier.data.datasources.orders.OrderDataSource
import com.mnasat.nashmi.courier.data.datasources.orders.RemoteOrderDataSource
import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSourceImpl
import com.mnasat.nashmi.courier.data.finance.wallet.data_source.WalletRemoteDataSource
import com.mnasat.nashmi.courier.data.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftDataSource
import org.koin.dsl.module

val dataSourceModule = module {
    factory { OrdersRemoteDataSource(get()) }
    factory {  FinanceLocalPreferencesDataSource(get()) }
    single {  RunningShiftDataSource(get()) }
    single<OrderDataSource> { RemoteOrderDataSource(get()) }
    factory { WalletRemoteDataSource(get()) }
    single<CourierProfileRelatedDataSource> { CourierProfileRelatedDataSourceImpl(get(),io()) }

}