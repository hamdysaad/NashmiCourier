package com.mnasat.nashmi.courier.data.remote.configrations

import android.content.Context
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.data_layer.APIConfig
import base.shgardi.basestructure.interfaces.NetworkErrorHandler
import com.jakewharton.retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import com.mnasat.nashmi.courier.data.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit

open class FinanceAPIConfig(
        private val app : App,
        private val limitApiInterceptor: LimitApiInterceptor,
        private val unAuthorizeInterceptor : UnAuthorizeIntercepter
) : APIConfig<FinanceApiServices>() {


    override fun addOKHttpConfig(client: OkHttpClient.Builder) {
        client.addInterceptor(limitApiInterceptor)
        super.addOKHttpConfig(client)
    }

    override fun addRetrofitConfig(retrofitBuilder: Retrofit.Builder) {
        super.addRetrofitConfig(retrofitBuilder)
        retrofitBuilder.addCallAdapterFactory(RxJava2CallAdapterFactory.create())

    }

    override fun  getApiService(): Class<FinanceApiServices> {
        return FinanceApiServices::class.java
    }

    override fun getBaseUrl(): String {
        return app.getBaseUrl()
    }

    override fun getErrorHandler(): NetworkErrorHandler? {
        return NetworkErrorHandlerImp()
    }

    override fun getContext(): Context? {
        return app.applicationContext
    }

    override fun getIsDebugBuild(): Boolean = app.getIsDebugBuild()

    override fun getUnAuthorizeIntercepter(): UnAuthorizeIntercepter? = unAuthorizeInterceptor

}