package com.mnasat.nashmi.courier.service

import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.accessToken
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.refreshToken
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken.RefreshTokenRequest


//class hold failed message when socket failed to invoke it

suspend fun refreshAccessToken(auth: Auth) {
    val req = RefreshTokenRequest()
    req.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
    req.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
    val refreshTokenResponse = ApiManager().networkInterface.getRefreshTokenAsync(req).await()
    if (refreshTokenResponse.isSuccessful) {
        accessToken = refreshTokenResponse.body()!!.response.accessToken
        refreshToken = refreshTokenResponse.body()!!.response.refreshToken
        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, accessToken)
        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)

        //Save Access token
        auth.saveAuthData(auth.getAuthData()?.also {
            it.accessToken  = accessToken
            it.refreshToken  = refreshToken
        })
    }
}


object FailedMessage {
    var event: String = ""
    lateinit var parameters: Any

    fun clear() {
        event = ""
    }
}