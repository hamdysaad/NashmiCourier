package com.mnasat.nashmi.courier.utilis

import android.os.ConditionVariable
import android.os.SystemClock
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import java.io.IOException
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.net.HttpURLConnection
import java.util.concurrent.atomic.AtomicBoolean

class TokenAuthenticator : Authenticator {

    companion object {
        var tokenAuthenticator: TokenAuthenticator? = null
        @Synchronized
        fun getInstance(): TokenAuthenticator {
            if (tokenAuthenticator == null) {
                tokenAuthenticator = TokenAuthenticator()
            }
            return tokenAuthenticator!!
        }
    }

    @Throws(IOException::class)
    override fun authenticate(route: Route?, response: Response): Request? {

        if (response.code() == 401) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
//                refreshToken()
             //   if (FastSave.getInstance().getString(IS_TOKEN_REFRESHED, "") == "false") {
                    syncRefreshToken()

                    return response.request().newBuilder()
                            .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                            .addHeader("Accept-Language", getAppLanguage())
                            .build()

                /*}else{
                    return null
                }
*/
            } else
                return null

        } else {
            return null
        }

    }


    /*private val LOCK = ConditionVariable(true)
    private val mIsRefreshing = AtomicBoolean(false)
    private val REFRESH_WAIT_TIMEOUT = 4000
    @Throws(IOException::class)
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {

        if (response.code() == HttpURLConnection.HTTP_UNAUTHORIZED  *//*|| response.networkResponse().toString()!! == "401 Unauthorized"*//*) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                if (mIsRefreshing.compareAndSet(false, true)) {
                    LOCK.close()
                    refreshToken(object : ResponseListener{
                        override fun onSuccess(response: retrofit2.Response<*>) {
                            LOCK.open()
                            mIsRefreshing.set(false)
                        }

                        override fun onFailure(response: retrofit2.Response<*>) {

                        }

                        override fun onFailure() {
                        }

                    })



                } else {
                    // Another thread is refreshing the token for us, let's wait for it.
                    val conditionOpened = LOCK.block(REFRESH_WAIT_TIMEOUT.toLong())

                    // If the next check is false, it means that the timeout expired, that is - the refresh
                    // stuff has failed.
                    if (conditionOpened) {

                        // another thread has refreshed this for us! thanks!
                        // sign the request with the new token and proceed
                        // return the outcome of the newly signed request
                        return  response.request().newBuilder()
                                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                                .addHeader("Accept-Language", getAppLanguage())
                                .build()
                    }
                }

            } else
                return null

        } else {
            return null
        }

        return response.request().newBuilder()
                .addHeader("Authorization", "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
                .addHeader("Accept-Language", getAppLanguage())
                .build()
    }*/
}


