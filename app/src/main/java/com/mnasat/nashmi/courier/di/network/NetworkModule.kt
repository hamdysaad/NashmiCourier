package com.mnasat.nashmi.courier.di.network

import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.kotlin.coroutines.CoroutineCallAdapterFactory
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.utilis.TokenAuthenticator
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import com.mnasat.nashmi.courier.utilis.syncRefreshToken
import dagger.Module
import dagger.Provides
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


@Module
class NetworkModule {

    @Provides
    @NetworkScope
    fun remoteConfig(): FirebaseRemoteConfig {
        val remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaults(R.xml.remote_config_defaults)
        return remoteConfig
    }


    @Provides
    @NetworkScope
    fun cacheExpiration(remoteConfig: FirebaseRemoteConfig): Long {
        val isUsingDeveloperMode = remoteConfig.info.configSettings.isDeveloperModeEnabled
        var cacheExpiration: Long = if (isUsingDeveloperMode) {
            0
        } else {
            1800 // 30 min in seconds.
        }

        return cacheExpiration
    }

    @Provides
    @NetworkScope
    fun networkInterface(retrofit: Retrofit): ApiEndpointInterface {
        return retrofit.create(ApiEndpointInterface::class.java)
    }

    @Provides
    @NetworkScope
    fun gson(): Gson {
        return GsonBuilder()
                .setLenient()
                .create()
    }


    @Provides
    @NetworkScope
    fun tokenAuthenticator(): TokenAuthenticator {
        return TokenAuthenticator.getInstance()
    }

    @Provides
    @NetworkScope
    fun retrofit(okHttpClient: OkHttpClient, gson: Gson, remoteConfig: FirebaseRemoteConfig, cacheExpiration: Long): Retrofit {

        val retrofitBuilder: Retrofit.Builder = Retrofit.Builder()
                .baseUrl(NetworkConstants.getBaseUrl())
//                .baseUrl(remoteConfig.getString("BASE_URL"))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addCallAdapterFactory(CoroutineCallAdapterFactory())
                .client(okHttpClient)
        val retrofit: Retrofit = retrofitBuilder.build()
        remoteConfig.fetch(cacheExpiration)
        remoteConfig.activateFetched()
        return retrofit
    }


    @Provides
    @NetworkScope
    fun loggingInterceptor(): HttpLoggingInterceptor {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        return loggingInterceptor
    }

    @Provides
    @NetworkScope
    fun dispatcher(): Dispatcher {
        val dispatcher = Dispatcher()
        dispatcher.maxRequests = 3
        //  dispatcher.maxRequestsPerHost = 1
        return dispatcher
    }

    @Provides
    @NetworkScope
    fun okHttpClient(tokenAuthenticator: TokenAuthenticator, loggingInterceptor: HttpLoggingInterceptor, dispatcher: Dispatcher): OkHttpClient {

        return OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request() //original request
                    val newRequest = request.newBuilder() //modified request
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .header("Connection", "close")
                            .build()

                    var response: Response? = null

                    try {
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
                    }catch (ex : Exception){
                        ex.printStackTrace()
                    }



                    response
                }
                .dispatcher(dispatcher)
                .addInterceptor(loggingInterceptor)
                .build()
    }


}
