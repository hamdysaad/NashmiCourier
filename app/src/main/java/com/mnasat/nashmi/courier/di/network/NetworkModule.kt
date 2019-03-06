package com.mnasat.nashmi.courier.di.network

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.di.network.NetworkScope

import dagger.Module
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import dagger.Provides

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
    fun okHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request()
                    val newRequest = request.newBuilder()
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .build()
                    chain.proceed(newRequest)
                }
                .addInterceptor(loggingInterceptor)
                .build()

    }


}
