package com.mnasat.nashmi.courier.utilis

import com.appizona.yehiahd.fastsave.FastSave
import java.io.IOException

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator : Authenticator {
    @Throws(IOException::class)
    override fun authenticate(route: Route?, response: Response): Request? {

        refreshToken()
       /* var accessToken = synchronized(TokenAuthenticator::class.java) {
            refreshToken()
        }*/
        return response.request().newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
//                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Accept-Language", getAppLanguage())
                .build()
    }
}


