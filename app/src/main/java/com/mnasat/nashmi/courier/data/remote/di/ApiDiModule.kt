package com.mnasat.nashmi.courier.data.remote.di

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.remote.*
import com.mnasat.nashmi.courier.data.remote.configrations.CourierAppAPIConfig
import com.mnasat.nashmi.courier.data.remote.configrations.FinanceAPIConfig
import com.mnasat.nashmi.courier.data.remote.configrations.PermitConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object ApiDiModule {

    @Provides
    @Singleton
    fun proviceLimitApiInterceptor() = LimitApiInterceptor(
        arrayOf(
            LimitModel(ApiUrlsConstants.NEW_RUNNING_ORDERS, 10, 20 * 1000L),
            LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000L),
            LimitModel(ApiUrlsConstants.ORDER_QUEUE, 5, 10 * 1000L)
        )
    )

    @Provides
    @Singleton
    fun baseAsyncApiService(
        app: App, authenticate: ShgardiAuthenticate
    ): ApiServices {
        return ApiServiceFactory.getService(CourierAppAPIConfig(app, authenticate))
    }

    @Provides
    @Singleton
    fun basePermitService(
        app: App,
        authenticate: ShgardiAuthenticate,
        debugEnvPrefs: DebugEnvPrefs
    ): PermitService {
        return ApiServiceFactory.getService(PermitConfig(app, authenticate,debugEnvPrefs))
    }

    @Provides
    @Singleton
    fun provideFinanceApiService(
        app: App,
        shgardiAuthenticate: ShgardiAuthenticate
    ): FinanceApiServices {
        return ApiServiceFactory.getService(FinanceAPIConfig(app, shgardiAuthenticate))
    }

}