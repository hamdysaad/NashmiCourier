package com.mnasat.nashmi.courier.revamp.base_integration.data

import android.content.Context
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import com.google.gson.Gson
import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import okhttp3.Dispatcher

class EndPointApiConfig(
    context: Context,
    dispatcher: Dispatcher,
    gson: Gson,
    remoteConfig: LimitApiInterceptor,
    signalRService: SignalRService,
    unAuthorizeIntercepter : UnAuthorizeIntercepter
) : CourierAppAPIConfig(context , dispatcher, gson, remoteConfig, signalRService , unAuthorizeIntercepter) {

    override fun <T> getApiService(): Class<T> {
        return ApiEndpointInterface::class.java as Class<T>
    }
}