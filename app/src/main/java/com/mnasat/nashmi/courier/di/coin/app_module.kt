package com.mnasat.nashmi.courier.di.coin

import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.clean.data.mapper.OrderModelMapper
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.NEW_RUNNING_ORDERS
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.ORDER_QUEUE
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import com.mnasat.nashmi.courier.data.remote.LimitModel
import com.mnasat.nashmi.courier.data.remote.configrations.EndPointApiConfig
import com.mnasat.nashmi.courier.presentation.models.ChatUnreadMessagesEventSingle
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.presentation.base.EventLiveDataSingle
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.presentation.base.AppBase
import com.mnasat.nashmi.courier.presentation.generalsocketlistener.CourierSuspendEventSingle
import org.koin.core.module.Module
import org.koin.dsl.module

fun getCourierAppModule(appBase: AppBase): Module {

    return  module {

        single {
            LimitApiInterceptor(
                    arrayOf(
                            LimitModel(NEW_RUNNING_ORDERS, 10, 20 * 1000),
                            LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000),
                            LimitModel(ORDER_QUEUE, 5, 10 * 1000)
                    )
            )
        }


        //SignalRService
        single { appBase.getCourierSocket() }

        single { ChatUnreadMessagesEventSingle(get()) }
        single { CourierSuspendEventSingle(get(),get()) }
        single { MyCustomNotificationHandler() }

        //EventLiveDataSingle
        single { EventLiveDataSingle.getInstance(get(), get()) }

        single { UpdateDriverLocationSingle(get() , get()) } // UpdateDriverLocationSingle


        //OrderProcess
        single { OrderProcess(get(), get()) }


        single {
            ApiServiceFactory.getService<ApiServices>(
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

        single{ OrderModelMapper()}


    }
}
