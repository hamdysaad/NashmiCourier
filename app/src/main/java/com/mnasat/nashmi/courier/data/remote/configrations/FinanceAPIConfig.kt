package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.shgardi.basecore.App
import com.shgardi.network.APIConfig
import retrofit2.Retrofit

open class FinanceAPIConfig(
    private val app: App,
) : APIConfig<FinanceApiServices>() {


    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder.addCallAdapterFactory(RxJava2CallAdapterFactory.create())

    }

    override fun getApiService(): Class<FinanceApiServices> {
        return FinanceApiServices::class.java
    }

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }


    override fun getContext(): Context? {
        return app.applicationContext
    }

    override fun getIsDebugBuild(): Boolean = app.getIsDebugBuild()
}