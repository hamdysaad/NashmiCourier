package com.mnasat.nashmi.courier.revamp.base_integration.data

import android.content.Context
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.data_layer.APIConfig
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.BuildConfig
import com.readystatesoftware.chuck.ChuckInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import okhttp3.Dispatcher
import retrofit2.converter.gson.GsonConverterFactory
import java.util.HashMap
import java.util.concurrent.TimeUnit

open class AppAPIConfig(
        val context : Context,
        val dispatcher: Dispatcher,
        val gson: Gson,
        val remoteConfig: FirebaseRemoteConfig,
        val cacheExpiration: Long,
        val unAuthorizeIntercepter : UnAuthorizeIntercepter) : APIConfig() {


    companion object {
        val BASE_URL = ApiConstants.BASE_URL
    }

    override fun addOKHttpConfig(client: OkHttpClient.Builder) {

        client.connectTimeout(100, TimeUnit.SECONDS)
                .writeTimeout(100, TimeUnit.SECONDS)
                .readTimeout(100, TimeUnit.SECONDS)
                .cache(null)
                .retryOnConnectionFailure(true)
                .addInterceptor(unAuthorizeIntercepter)
                .dispatcher(dispatcher)


        if (BuildConfig.QA in listOf(FlavorType.DEV.value, FlavorType.STAGING.value))
            client.addInterceptor(ChuckInterceptor(context))
    }

    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {

        retrofitBuilder
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addCallAdapterFactory(CoroutineCallAdapterFactory())

        remoteConfig.fetch(cacheExpiration)
        remoteConfig.activateFetched()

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
        return HashMap<String, String>()
    }

}