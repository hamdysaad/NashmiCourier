package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import android.content.Context
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.GsonBuilder
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.mnasat.nashmi.courier.R


class ApiManager() {
    var apiManager: ApiManager? = null
    private var retrofit: Retrofit? = null
    lateinit var networkInterface: ApiEndpointInterface
    private var httpClient: OkHttpClient.Builder? = null
    private var builder: Retrofit.Builder? = null
    private lateinit var mContext: Context
    private var loggingInterceptor: HttpLoggingInterceptor? = null
    private lateinit var remoteConfig: FirebaseRemoteConfig
    var cacheExpiration: Long? =null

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

    fun initFireBaseRemoteConfig(){
        remoteConfig = FirebaseRemoteConfig.getInstance()
        remoteConfig.setDefaults(R.xml.remote_config_defaults)
        val isUsingDeveloperMode = remoteConfig.info.configSettings.isDeveloperModeEnabled
         cacheExpiration = if (isUsingDeveloperMode) {
            0
        } else {
            1800 // 1 hour in seconds.
        }
    }

    private fun init() {
        initFireBaseRemoteConfig()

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
//                .baseUrl(ApiUrls.BASE_URL)
                .baseUrl(remoteConfig.getString("BASE_URL"))
                .addConverterFactory(GsonConverterFactory.create())

        remoteConfig.fetch(cacheExpiration!!)
        remoteConfig.activateFetched()

        retrofit = builder!!.client(httpClient!!.build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

        networkInterface = retrofit!!.create(ApiEndpointInterface::class.java)
    }

}