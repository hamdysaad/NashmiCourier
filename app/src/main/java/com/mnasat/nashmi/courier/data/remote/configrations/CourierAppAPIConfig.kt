package com.mnasat.nashmi.courier.data.remote.configrations

import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.network.BaseApiServiceConfig
import retrofit2.Retrofit

open class CourierAppAPIConfig() : BaseApiServiceConfig<ApiServices>() {

    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder.addCallAdapterFactory(RxJava2CallAdapterFactory.create())
    }

    override fun getApiService(): Class<ApiServices> {
        return ApiServices::class.java
    }

}