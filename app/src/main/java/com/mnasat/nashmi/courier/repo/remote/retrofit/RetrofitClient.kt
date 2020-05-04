package com.mnasat.nashmi.courier.repo.remote.retrofit


import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {

    private final val BASE_URL = NetworkConstants.getBaseUrl()
    private var retrofit: Retrofit? = null

    // use singleton design pattern to create single instance of RetrofitClient for the app
    val instance: Retrofit?
        get() {
            if (retrofit == null) {
                retrofit = Retrofit.Builder()
                        .baseUrl(BASE_URL).addConverterFactory(GsonConverterFactory.create())
                        .build()
            }
            return retrofit
        }



}