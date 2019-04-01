package com.mnasat.nashmi.courier.di.network

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.utilis.TokenAuthenticator
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module(includes = [(NetworkModule::class)])
class RetrofitModule {
//    private lateinit var remoteConfig: FirebaseRemoteConfig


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



}