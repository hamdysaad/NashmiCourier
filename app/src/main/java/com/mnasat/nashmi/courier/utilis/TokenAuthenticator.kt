package com.mnasat.nashmi.courier.utilis

import com.appizona.yehiahd.fastsave.FastSave
import java.io.IOException

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator : Authenticator {
    var counter = 0
    @Throws(IOException::class)
    override fun authenticate(route: Route?, response: Response): Request? {

        if (response.code() == 401) {
            counter++
            if (counter < 2)
                refreshToken()
        }
        return response.request().newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .build()
    }


}


