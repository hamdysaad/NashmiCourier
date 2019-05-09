package com.mnasat.nashmi.courier.utilis

import android.os.ConditionVariable
import android.os.SystemClock
import com.appizona.yehiahd.fastsave.FastSave
import java.io.IOException

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.util.concurrent.atomic.AtomicBoolean

class TokenAuthenticator : Authenticator {
    private val LOCK = ConditionVariable(true)
    private val mIsRefreshing = AtomicBoolean(false)

    /* @Throws(IOException::class)
     override fun authenticate(route: Route?, response: Response): Request? {

         if (response.code() == 401 || response.code().toString() == "401 Unauthorized" *//*|| response.networkResponse().toString()!! == "401 Unauthorized"*//*) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                refreshToken()

            }else
                return null

        } else {
            return null
        }

        return response.request().newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .build()
    }*/

    @Throws(IOException::class)
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {

        if (response.code() == 401 || response.code().toString() == "401 Unauthorized" /*|| response.networkResponse().toString()!! == "401 Unauthorized"*/) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                refreshToken()
                SystemClock.sleep(1000);

            } else
                return null

        } else {
            return null
        }

        return response.request().newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .build()
    }
}


