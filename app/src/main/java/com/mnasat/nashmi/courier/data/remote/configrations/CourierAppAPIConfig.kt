package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.basecore.App
import com.shgardi.network.APIConfig
import retrofit2.Retrofit

open class CourierAppAPIConfig(
    private val app: App,
) : APIConfig<ApiServices>() {


    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder.addCallAdapterFactory(RxJava2CallAdapterFactory.create())
    }

    override fun getApiService(): Class<ApiServices> {
        return ApiServices::class.java
    }

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getContext(): Context? {
        return app.applicationContext
    }

    override fun getIsDebugBuild(): Boolean = app.getIsDebugBuild()
}