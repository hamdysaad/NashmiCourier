package com.mnasat.nashmi.courier.revamp.base_integration.coin

import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.revamp.base_integration.data.AppAPIConfig
import com.mnasat.nashmi.courier.revamp.base_integration.data.EndPointApiConfig
import com.mnasat.nashmi.courier.revamp.base_integration.data.NetworkModule
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.utilis.LogoutUtils
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {

    //SignalRService
    single { SignalRService.getInstance()   }

    //OrderProcess
    single { OrderProcess(get() , get())}

    single { ApiServiceFactory.getService<ApiService>(
            AppAPIConfig(
                    get(),
                    get () ,
                    get() ,
                    get() ,
                    get() ,
                    get()
            )
    ) }//ApiService

     single { ApiServiceFactory.getService<ApiEndpointInterface>(
             EndPointApiConfig(
                     get(),
                    get () ,
                    get() ,
                    get() ,
                    get() ,
                    get()
            )
    ) }//ApiEndpointInterface



     single { NetworkModule.retrofit(
             get(), //OKHttpClient
             get(), //Json
             get(), //Firebase Remote config
            get() //cheExpiration
     ) }//Retrofit

     single { NetworkModule.okHttpClient(
             get(), //UnAuthorizeIntercepter
             get(), //HttpLoggingInterceptor
             get() //Dispatcher
     ) }//okHttpClient

    single { NetworkModule.remoteConfig() }//FirebaseRemoteConfig

    single { NetworkModule.cheExpiration(get()) }//cheExpiration

    single { LogoutUtils(get()) }//LogoutUtils



}
