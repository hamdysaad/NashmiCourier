package com.mnasat.nashmi.courier.di.coin

import base.shgardi.basestructure.app_base.koin.io
import base.shgardi.basestructure.data.chat.datasources.ChatSocketDataSource
import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSourceImpl
import com.mnasat.nashmi.courier.data.finance.wallet.data_source.WalletRemoteDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftDataSource
import org.koin.dsl.module

val dataSourceModule = module {
    factory { ChatSocketDataSource(get()) }
    factory { OrdersRemoteDataSource(get()) }
    factory {  FinanceLocalPreferencesDataSource(get()) }
    single {  RunningShiftDataSource(get()) }
    factory { WalletRemoteDataSource(get()) }
    single<CourierProfileRelatedDataSource> { CourierProfileRelatedDataSourceImpl(get(),io()) }

}