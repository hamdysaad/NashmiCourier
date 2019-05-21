package com.mnasat.nashmi.courier.di.network

import android.app.Application
import android.content.Context
import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.mnasat.nashmi.courier.di.network.NetworkScope

import dagger.Module
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

import dagger.Provides
import okhttp3.Response
import com.jakewharton.retrofit2.adapter.rxjava2.Result.response
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.network.HttpInterceptor
import okhttp3.Dispatcher
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton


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
        return TokenAuthenticator()
    }

    @Provides
    @NetworkScope
    fun retrofit(okHttpClient: OkHttpClient, gson: Gson, remoteConfig: FirebaseRemoteConfig, cacheExpiration: Long): Retrofit {

        var retrofitBuilder: Retrofit.Builder = Retrofit.Builder()
                //                .baseUrl(ApiUrls.BASE_URL)
                .baseUrl(remoteConfig.getString("BASE_URL"))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .client(okHttpClient)
        var retrofit: Retrofit = retrofitBuilder.build()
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
    fun dispatcher() : Dispatcher{
        val dispatcher = Dispatcher()
        dispatcher.maxRequests = 3
        return dispatcher
    }

    @Provides
    @NetworkScope
    fun okHttpClient(tokenAuthenticator: TokenAuthenticator, loggingInterceptor: HttpLoggingInterceptor,dispatcher: Dispatcher): OkHttpClient {

        return OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request()
                    val newRequest = request.newBuilder()
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .build()
                     /*var response = chain.proceed(newRequest)

                     if (response.code() == 401 || response.code() == 400) {
                         if (FastSave.getInstance().getString(IS_TOKEN_REFRESHED, "") == "false")
                             refreshToken()
                         else
                             return@addInterceptor response
                     }*/
//                    response
                    chain.proceed(newRequest)
                }
                .dispatcher(dispatcher)
                .authenticator(tokenAuthenticator)
                .addInterceptor(loggingInterceptor)
                .build()
    }


}
