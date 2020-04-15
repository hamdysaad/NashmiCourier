package com.mnasat.nashmi.courier.service

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.accessToken
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.refreshToken
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken.RefreshTokenRequest


//class hold failed message when socket failed to invoke it

suspend fun refreshAccessToken() {
    val req = RefreshTokenRequest()
    req.accessToken = accessToken
    req.refreshToken = refreshToken
    val refreshTokenResponse = ApiManager().networkInterface.getRefreshTokenAsync(req).await()
    if (refreshTokenResponse.isSuccessful) {
        accessToken = refreshTokenResponse.body()!!.response.accessToken
        refreshToken = refreshTokenResponse.body()!!.response.refreshToken
        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, accessToken)
        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)
    }
}


object FailedMessage {
    var event: String = ""
    lateinit var parameters: Any

    fun clear() {
        event = ""
    }
}