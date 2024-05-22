package com.mnasat.nashmi.courier.data.remote.configrations

import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.shgardi.basecore.App
import com.shgardi.network.BaseApiServiceConfig
import retrofit2.Retrofit

open class FinanceAPIConfig(
    private val app: App,
) : BaseApiServiceConfig<FinanceApiServices>() {


    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder.addCallAdapterFactory(RxJava2CallAdapterFactory.create())

    }

    override fun getApiService(): Class<FinanceApiServices> {
        return FinanceApiServices::class.java
    }
}