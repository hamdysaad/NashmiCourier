package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.data_layer.APIConfig
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import com.mnasat.nashmi.courier.revamp.base_integration.auth.Auth
import com.mnasat.nashmi.courier.utilis.*
import okhttp3.Dispatcher
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.converter.gson.GsonConverterFactory
import java.util.HashMap
import java.util.concurrent.TimeUnit

class AppAPIConfig(
        val auth: Auth,
        val dispatcher: Dispatcher,
        val loggingInterceptor: HttpLoggingInterceptor,
        val gson: Gson,
        val remoteConfig: FirebaseRemoteConfig,
        val cacheExpiration: Long) : APIConfig() {


    companion object {
        val BASE_URL = ApiConstants.BASE_URL
    }

    override fun addOKHttpConfig(client: OkHttpClient.Builder) {

        client.connectTimeout(100, TimeUnit.SECONDS)
                .writeTimeout(100, TimeUnit.SECONDS)
                .readTimeout(100, TimeUnit.SECONDS)
                .cache(null)
                .retryOnConnectionFailure(true)
                .addInterceptor { chain ->
                    val request = chain.request() //original request
                    val newRequest = request.newBuilder() //modified request
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .header("Connection", "close")
                            .build()

                    var response: Response? = null
                    response = chain.proceed(newRequest)
                    if (response?.code() == 401) {
                        syncRefreshToken()
                        val newRequest = request.newBuilder() //modified request with the new access token
                                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                                .addHeader("Accept-Language", getAppLanguage())
                                .header("Connection", "close")
                                .build()

                        response = chain.proceed(newRequest) // proceed with the response
                    }



                    response!!
                }
                .dispatcher(dispatcher)
//                .addInterceptor(loggingInterceptor)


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