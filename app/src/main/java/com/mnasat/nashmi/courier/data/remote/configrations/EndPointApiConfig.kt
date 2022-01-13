package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import com.google.gson.Gson
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import okhttp3.Dispatcher

class EndPointApiConfig(
        context: Context,
        dispatcher: Dispatcher,
        gson: Gson,
        remoteConfig: LimitApiInterceptor,
        courierSignalRService: CourierSignalRService,
        unAuthorizeInterceptor : UnAuthorizeIntercepter
) : CourierAppAPIConfig(context , dispatcher, gson, remoteConfig, courierSignalRService , unAuthorizeInterceptor) {

    override fun <T> getApiService(): Class<T> {
        return ApiServices::class.java as Class<T>
    }
}