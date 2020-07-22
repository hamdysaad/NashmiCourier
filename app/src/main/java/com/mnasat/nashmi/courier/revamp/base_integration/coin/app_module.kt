package com.mnasat.nashmi.courier.revamp.base_integration.coin

import base.shgardi.basestructure.data_layer.ApiServiceFactory
import base.shgardi.basestructure.data_layer.ContextProviders
import com.mnasat.nashmi.courier.revamp.base_integration.auth.Auth
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.revamp.base_integration.data.AppAPIConfig
import com.mnasat.nashmi.courier.revamp.base_integration.data.NetworkModule
import com.mnasat.nashmi.courier.revamp.order.OrderPref
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {


    //OrderProcess
    single { OrderProcess(get() ,  get())}

    //OrderPref
    single { OrderPref(get()) }

    //SignalRService
    single { SignalRService.getInstance() }


    single { ApiServiceFactory.getService<ApiService>( AppAPIConfig(get () , get() , get() , get() , get() ,get())) }//ApiService
    single { ContextProviders.getInstance() }//ContextProvidersd
    single { NetworkModule().loggingInterceptor() }//loggingInterceptor
    single { NetworkModule().dispatcher() }//dispatcher
    single { NetworkModule().gson() }//Gson
    single { NetworkModule().remoteConfig() }//FirebaseRemoteConfig
    single { NetworkModule().cheExpiration(get()) }//cheExpiration
    single { Auth(get ()) }


}
