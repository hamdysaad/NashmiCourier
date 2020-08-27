package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import com.mnasat.nashmi.courier.utilis.syncRefreshToken
import okhttp3.Interceptor
import okhttp3.Response
import org.koin.core.KoinComponent
import org.koin.core.inject

class UnAuthorizeIntercepter  : Interceptor  , KoinComponent{

    val auth by inject<Auth> ()

    override fun intercept(chain: Interceptor.Chain): Response? {

        val request = chain.request() //original request
        val newRequest = request.newBuilder() //modified request
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .header("Connection", "close")
                .build()

        var response: Response? = null

        response = chain.proceed(newRequest)
        if (response?.code() == 401) {
            syncRefreshToken(auth)
            val newRequest = request.newBuilder() //modified request with the new access token
                    .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                    .addHeader("Accept-Language", getAppLanguage())
                    .header("Connection", "close")
                    .build()

            response = chain.proceed(newRequest) // proceed with the response
        }


        return response
    }
}