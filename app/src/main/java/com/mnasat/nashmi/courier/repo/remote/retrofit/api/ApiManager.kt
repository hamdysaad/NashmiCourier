package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import android.content.Context
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.GsonBuilder
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiManager() {
    var apiManager: ApiManager? = null
    private var retrofit: Retrofit? = null
    lateinit var networkInterface: ApiEndpointInterface
    private var httpClient: OkHttpClient.Builder? = null
    private var builder: Retrofit.Builder? = null
    private lateinit var mContext: Context
    private var loggingInterceptor: HttpLoggingInterceptor? = null


    init {
        init()
    }

    @Synchronized
    fun getInstance(context: Context): ApiManager {
        mContext = context
        if (apiManager == null) {
            apiManager = ApiManager()
        }
        return apiManager!!
    }


    private fun init() {
        loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor!!.level = HttpLoggingInterceptor.Level.BODY
        httpClient = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request()
                    val newRequest = request.newBuilder()
                            .addHeader("Authorization","Bearer "+FastSave.getInstance().getString(USER_ACCESS_TOKEN,""))
                            .addHeader("Accept-Language",getAppLanguage())
                            .build()
                    chain.proceed(newRequest)
                }

        httpClient!!.addInterceptor(loggingInterceptor)


        val gson = GsonBuilder()
                .setLenient()
                .create()

        builder = Retrofit.Builder()
                .baseUrl(ApiUrls.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())

        retrofit = builder!!.client(httpClient!!.build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

        networkInterface = retrofit!!.create(ApiEndpointInterface::class.java)
    }

}