package com.mnasat.nashmi.courier.revamp.base_integration.data

import base.shgardi.basestructure.App_base.RefreshTokenModel
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.auth.AuthData
import base.shgardi.basestructure.App_base.data.BaseApiService
import base.shgardi.basestructure.App_base.data.LogoutCallback
import base.shgardi.basestructure.App_base.getAppLanguage
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.koin.core.KoinComponent
import org.koin.core.inject
import timber.log.Timber
import java.lang.Exception
import java.util.HashMap

class UnAuthorizeIntercepter private constructor(val auth: Auth, val callback: LogoutCallback) : Interceptor, KoinComponent {


    val baseApiService: BaseApiService by inject()


    @Synchronized
    override fun intercept(chain: Interceptor.Chain): Response? {

        val request = chain.request() //original request

        val response = addHeaderToRequest(request.newBuilder() , auth.getAuthData())?.build()?.let {
                chain.proceed(it)
            }

        if (response?.code() == 401) {

           return callRefreshAuthData()?.let {
               addHeaderToRequest(request.newBuilder() , it)?.build()?.let {req ->
                   chain.proceed(req)
               }
            } ?: response
        }


        return response
    }

    private fun addHeaderToRequest(
        builder: Request.Builder?,
        authData: AuthData?
    ): Request.Builder? {

        builder ?: return null

        val headers = getHeaders(authData)

        headers?.forEach {
            builder.header(it.key, it.value)
        }

        return builder
    }


    @Synchronized
    fun callRefreshAuthData(onSucces : ((AuthData?) -> Unit)? = null , onFailed : (() -> Unit) ? = null): AuthData? {

        Timber.e("getAuthData")

        return baseApiService.refreshToken(RefreshTokenModel().apply {
            accessToken = auth.getAccessToken()
            refreshToken = auth.getRefreshToken()
        }).execute().let { res ->



            if (res.isSuccessful) {

                res.body()?.let { body ->

                    body.response.let { resBody ->

                        auth.getAuthData()?.apply {
                            accessToken = resBody.access_token
                            refreshToken = resBody.refreshToken

                            auth.saveAuthData(this) // save new access & refresh token
                            onSucces?.invoke(auth.getAuthData())
                        }
                    }
                }
            } else {

                Timber.e("callRefreshAuthData fail")

                //if not logged in
                if(auth.isLoggedIn()){
                    auth.logout()
                    callback.onLogout()
                }
                onFailed?.invoke()
                null
            }
        }
    }


    private fun getHeaders(authData: AuthData?): HashMap<String, String>? {
        return HashMap<String, String>().apply {
            put("Authorization", "Bearer " + authData?.accessToken)
            put("Accept-Language", getAppLanguage())
            put("Api-Key", "992955da-81c6-4725-b6bd-e15423b42ce7")
            put("Connection", "close")
        }
    }


    companion object{

        private var instance : UnAuthorizeIntercepter ? = null

        @Synchronized
        fun getInstance(auth: Auth , callback: LogoutCallback): UnAuthorizeIntercepter? {

            if(instance == null)
                instance = UnAuthorizeIntercepter(auth , callback)

            return instance

        }

    }
}