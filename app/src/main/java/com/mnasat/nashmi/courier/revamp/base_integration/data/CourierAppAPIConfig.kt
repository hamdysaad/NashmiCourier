package com.mnasat.nashmi.courier.revamp.base_integration.data

import android.content.Context
import base.shgardi.basestructure.App_base.data.AppAPIConfig
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import okhttp3.Dispatcher
import retrofit2.converter.gson.GsonConverterFactory
import java.util.HashMap

open class CourierAppAPIConfig(
        context : Context,
        dispatcher: Dispatcher,
        gson: Gson,
        val limitAPIIntercepter:  LimitAPIIntercepter,
        unAuthorizeIntercepter : UnAuthorizeIntercepter) : AppAPIConfig(context , dispatcher , unAuthorizeIntercepter , gson) {


    companion object {
        val BASE_URL = ApiConstants.BASE_URL
    }

    override fun addOKHttpConfig(client: OkHttpClient.Builder) {

        client.addInterceptor(limitAPIIntercepter)

        super.addOKHttpConfig(client)

        /*client.connectTimeout(100, TimeUnit.SECONDS)
                .writeTimeout(100, TimeUnit.SECONDS)
                .readTimeout(100, TimeUnit.SECONDS)
                .cache(null)
                .retryOnConnectionFailure(true)
                .addInterceptor(unAuthorizeIntercepter)
                .dispatcher(dispatcher)


        if (BuildConfig.QA in listOf(FlavorType.DEV.value, FlavorType.STAGING.value))
            client.addInterceptor(ChuckInterceptor(context))*/
    }

    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {

        super.addRetrofitConfig(retrofitBuilder)

        retrofitBuilder
//                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
//                .addCallAdapterFactory(CoroutineCallAdapterFactory())
//
//        remoteConfig.fetch(cacheExpiration)
//        remoteConfig.activateFetched()

    }

    override fun <T> getApiService(): Class<T> {
        return ApiService::class.java as Class<T>
    }

    override fun getBaseUrl(): String {
        return BASE_URL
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