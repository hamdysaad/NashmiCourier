package com.mnasat.nashmi.courier.di.coin

import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.data.remote.ApiService
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.NEW_RUNNING_ORDERS
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.ORDER_QUEUE
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import com.mnasat.nashmi.courier.data.remote.LimitModel
import com.mnasat.nashmi.courier.data.remote.configrations.CourierAppAPIConfig
import com.mnasat.nashmi.courier.data.remote.configrations.EndPointApiConfig
import com.mnasat.nashmi.courier.presentation.models.ChatUnreadMessagesEventSingle
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.base.EventLiveDataSingle
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {

    //SignalRService
    single {
        LimitApiInterceptor(
            arrayOf(
                LimitModel(NEW_RUNNING_ORDERS, 10, 20 * 1000),
                LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000),
                LimitModel(ORDER_QUEUE, 5, 10 * 1000)
            )
        )
    }


    single { ChatUnreadMessagesEventSingle(get()) }
    single { MyCustomNotificationHandler() }

    //EventLiveDataSingle
    single { EventLiveDataSingle.getInstance(get(), get()) }

    single { UpdateDriverLocationSingle(get()) } // UpdateDriverLocationSingle


    //SignalRService
    single { SignalRService.getInstance() }

    //OrderProcess
    single { OrderProcess(get(), get()) }

    single {
        ApiServiceFactory.getService<ApiService>(
            CourierAppAPIConfig(
                get(),
                get(),
                get(),
                get(),
                get(),
                get()
            )
        )
    }//ApiService

    single {
        ApiServiceFactory.getService<ApiEndpointInterface>(
            EndPointApiConfig(
                get(),
                get(),
                get(),
                get(),
                get(),
                get()
            )
        )
    }//ApiEndpointInterface


    single {
        NetworkModule.retrofit(
            get(), //OKHttpClient
            get(), //Json
            get(), //Firebase Remote config
            get() //cheExpiration
        )
    }//Retrofit

    single {
        NetworkModule.okHttpClient(
            get(), //UnAuthorizeIntercepter
            get(), //HttpLoggingInterceptor
            get() //Dispatcher
        )
    }//okHttpClient

    single { NetworkModule.remoteConfig() }//FirebaseRemoteConfig

    single { NetworkModule.cheExpiration(get()) }//cheExpiration

    single { LogoutUtils(get()) }//LogoutUtils


}
