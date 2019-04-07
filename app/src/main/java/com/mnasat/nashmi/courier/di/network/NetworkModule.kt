package com.mnasat.nashmi.courier.di.network

import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.di.network.NetworkScope
import com.mnasat.nashmi.courier.utilis.TokenAuthenticator

import dagger.Module
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import com.mnasat.nashmi.courier.utilis.refreshToken
import dagger.Provides
import okhttp3.Response
import com.jakewharton.retrofit2.adapter.rxjava2.Result.response
import java.util.concurrent.TimeUnit


@Module
class NetworkModule {

    @Provides
    @NetworkScope
    fun loggingInterceptor(): HttpLoggingInterceptor {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY
        return loggingInterceptor
    }


    @Provides
    @NetworkScope
    fun okHttpClient(tokenAuthenticator: TokenAuthenticator, loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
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

                    chain.proceed(newRequest)

                }
                .authenticator(tokenAuthenticator)
                .addInterceptor(loggingInterceptor)
                .build()
    }


}
