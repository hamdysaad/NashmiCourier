package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import base.shgardi.basestructure.App_base.data.AppAPIConfig
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.gson.Gson
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.*

open class CourierAppAPIConfig(
        context : Context,
        dispatcher: Dispatcher,
        gson: Gson,
        val limitApiInterceptor: LimitApiInterceptor,
        val courierSignalRService: CourierSignalRService,
        unAuthorizeInterceptor : UnAuthorizeIntercepter
) : AppAPIConfig(context , dispatcher , unAuthorizeInterceptor , gson) {


    init {
        unAuthorizeInterceptor.onRefreshTokenSuccess = {courierSignalRService.reconnect()}
    }

    override fun addOKHttpConfig(client: OkHttpClient.Builder) {

        client.addInterceptor(limitApiInterceptor)

        super.addOKHttpConfig(client)
    }

    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {

        super.addRetrofitConfig(retrofitBuilder)

        retrofitBuilder
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())

    }

    override fun <T> getApiService(): Class<T> {
        return ApiServices::class.java as Class<T>
    }

    override fun getBaseUrl(): String {
        return super.getBaseUrl()
    }

    override fun getErrorHandler(): NetworkErrorHandler? {
        return NetworkErrorHandlerImp()
    }


    override fun getHeaders(): HashMap<String, String>? {
        return HashMap<String, String>().apply {
            put("AppVersion", "Android-Courier-${BuildConfig.VERSION_NAME}")
        }
    }

}