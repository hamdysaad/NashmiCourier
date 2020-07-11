package com.mnasat.nashmi.courier.revamp.base_integration.coin

import base.shgardi.basestructure.data_layer.ApiServiceFactory
import base.shgardi.basestructure.data_layer.ContextProviders
import com.mnasat.nashmi.courier.revamp.base_integration.auth.Auth
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.revamp.base_integration.data.AppAPIConfig
import com.mnasat.nashmi.courier.revamp.base_integration.data.NetworkModule
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {

    single { ApiServiceFactory.getService<ApiService>( AppAPIConfig(get () , get() , get() , get() , get() ,get())) }//ApiService
    single { ContextProviders.getInstance() }//ContextProvidersd
    single { NetworkModule().loggingInterceptor() }//loggingInterceptor
    single { NetworkModule().dispatcher() }//dispatcher
    single { NetworkModule().gson() }//Gson
    single { NetworkModule().remoteConfig() }//FirebaseRemoteConfig
    single { NetworkModule().cheExpiration(get()) }//cheExpiration
    single { Auth(get ()) }


}
