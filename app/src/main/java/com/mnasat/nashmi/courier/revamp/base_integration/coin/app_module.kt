package com.mnasat.nashmi.courier.revamp.base_integration.coin

import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.NEW_RUNNING_ORDERS
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.ORDER_QUEUE
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.revamp.base_integration.EventLiveDataSingle
import com.mnasat.nashmi.courier.revamp.base_integration.data.*
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatUnreadMessagesEventSingle
import com.mnasat.nashmi.courier.utilis.LogoutUtils
import com.mnasat.nashmi.courier.utilis.UpdateDriverLocationSingle
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {

    //SignalRService
    single {
        LimitAPIIntercepter(
                arrayOf(
                        LimitModel(NEW_RUNNING_ORDERS, 10, 20 * 1000)
                        , LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000)
                        , LimitModel(ORDER_QUEUE, 5, 10 * 1000)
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
