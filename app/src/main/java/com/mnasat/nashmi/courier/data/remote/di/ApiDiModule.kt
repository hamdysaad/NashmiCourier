package com.mnasat.nashmi.courier.data.remote.di

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import com.mnasat.nashmi.courier.data.remote.LimitModel
import com.mnasat.nashmi.courier.data.remote.configrations.CourierAppAPIConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object ApiDiModule  {

    @Provides
    @Singleton
    fun proviceLimitApiInterceptor() =  LimitApiInterceptor(
        arrayOf(
            LimitModel(ApiUrlsConstants.NEW_RUNNING_ORDERS, 10, 20 * 1000L),
            LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000L),
            LimitModel(ApiUrlsConstants.ORDER_QUEUE, 5, 10 * 1000L)
        )
    )

    @Provides
    @Singleton
    fun baseAsyncApiService(app : App, limitApiInterceptor: LimitApiInterceptor, unAuthorizeInterceptor : UnAuthorizeIntercepter
    ) : ApiServices {
        return ApiServiceFactory.getService(CourierAppAPIConfig(app , limitApiInterceptor, unAuthorizeInterceptor))
    }

}