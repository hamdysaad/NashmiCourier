package com.mnasat.nashmi.courier.service

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SocketServiceRepo {


    @Synchronized
    fun refreshToken(responseListener: ResponseListener) {

        FastSave.getInstance().saveString(IS_TOKEN_BEING_REFRESHED,"true")

        var oldAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")

        var baseResponse: LoginResponse
        val refreshTokenModel = RefreshTokenModel()
        if (oldAccessToken.isNotEmpty() && FastSave.getInstance().getString(REFRESH_TOKEN, "").isNotEmpty()) {
            refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
            refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
            val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
            callRefresh.enqueue(object : Callback<LoginResponse> {
                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    t.printStackTrace()
                    FastSave.getInstance().saveString(IS_TOKEN_BEING_REFRESHED,"false")

                }

                override fun onResponse(call: Call<LoginResponse>, refreshResponse: Response<LoginResponse>) {
                    //https status error
                    FastSave.getInstance().saveString(IS_TOKEN_BEING_REFRESHED,"false")
                    if (!refreshResponse.isSuccessful) {


                        return
                    }
                    //parse response
                    if (refreshResponse.code() == 200) {
                        baseResponse = refreshResponse.body() as LoginResponse
                        if (baseResponse.response != null && baseResponse.status == "Success") {

                            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "true")
                            if (oldAccessToken != baseResponse.response.access_token) {
                                FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
                                FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
                                responseListener.onSuccess(refreshResponse);
                            } else {
//                                logOut()
                                responseListener.onFailure()
                                return
                            }
                        } else {
//                            logOut()
                            responseListener.onFailure()

                            return
                        }

                    } else {
                        responseListener.onFailure()

//                        logOut()
                        return
                    }
                }
            })
        } else {
//            logOut()
            FastSave.getInstance().saveString(IS_TOKEN_BEING_REFRESHED,"false")
            responseListener.onFailure()
            return
        }
    }
}