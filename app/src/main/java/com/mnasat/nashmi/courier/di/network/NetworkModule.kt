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
                .addInterceptor { chain ->
                    val request = chain.request()
                    val newRequest = request.newBuilder()
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .build()
                    //this block is add newly
                  /*  val response: Response = chain.proceed(newRequest)
                    if (response.code() == 401) {
                        refreshToken()
                    }*/

                   /* var tryCount = 0
                    while ((chain.proceed(newRequest).code()==401 || chain.proceed(newRequest).code()==400 )&& tryCount < 2) {
                        Log.d("intercept", "Request is not successful - $tryCount")
                        tryCount++
                        // retry the request
                        chain.proceed(newRequest)
                    }*/
                    chain.proceed(newRequest)

                }
                .authenticator(tokenAuthenticator)
                .addInterceptor(loggingInterceptor)
                .build()
    }


}
