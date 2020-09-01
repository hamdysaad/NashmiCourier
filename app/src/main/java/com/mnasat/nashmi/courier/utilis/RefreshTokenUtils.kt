package com.mnasat.nashmi.courier.utilis

import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


@Synchronized
fun refreshToken(auth: Auth) {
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

            }

            override fun onResponse(call: Call<LoginResponse>, refreshResponse: Response<LoginResponse>) {
                //https status error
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
                            //Save Access token
                            auth.saveAuthData(auth.getAuthData()?.also {
                                it.accessToken  = baseResponse.response.access_token
                                it.refreshToken  = baseResponse.response.refreshToken
                            })

                        } else {
                            logOut()
                            return
                        }
                    } else {
                        logOut()
                        return
                    }

                } else {
                    logOut()
                    return
                }
            }
        })
    } else {
        logOut()
        return
    }
}





@Synchronized
fun refreshToken(responseListener: ResponseListener , auth : Auth) {
    var oldAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")

    var baseResponse: LoginResponse
    val refreshTokenModel = RefreshTokenModel()
    if (oldAccessToken.isNotEmpty() && FastSave.getInstance().getString(REFRESH_TOKEN, "").isNotEmpty()) {
        refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")

        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")

        val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
        callRefresh.enqueue(object : Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                t.printStackTrace()

            }

            override fun onResponse(call: Call<LoginResponse>, refreshResponse: Response<LoginResponse>) {
                //https status error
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

                            //Save Access token
                            auth.saveAuthData(auth.getAuthData()?.also {
                                it.accessToken  = baseResponse.response.access_token
                                it.refreshToken  = baseResponse.response.refreshToken
                            })


                            responseListener.onSuccess(refreshResponse)

                        } else {
                            logOut()
                            return
                        }
                    } else {
                        logOut()
                        return
                    }

                } else {
                    logOut()
                    return
                }
            }
        })
    } else {
        logOut()
        return
    }
}

@Synchronized
fun logOut() {
  //  MainActivity.instance?.stopService()

    FastSave.getInstance().saveString(IS_TOKEN_REFRESHED, "false")
    FastSave.getInstance().clearSession()
    FirebaseAuth.getInstance().signOut()
 //   restartApp(NashmiApplication.instance!!)


    restartToActivity(NashmiApplication.instance!!.baseContext)
}

@Synchronized
fun syncRefreshToken(auth : Auth) {
    var oldAccessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")

    var baseResponse: LoginResponse
    val refreshTokenModel = RefreshTokenModel()
    if (oldAccessToken.isNotEmpty() && FastSave.getInstance().getString(REFRESH_TOKEN, "").isNotEmpty()) {
        refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")

        val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
        val refreshResponse: Response<LoginResponse> = callRefresh.execute()
        if (refreshResponse.code() == 200) {
            baseResponse = refreshResponse.body() as LoginResponse
            if (baseResponse.response != null && baseResponse.status == "Success") {
                if (oldAccessToken != baseResponse.response.access_token) {
                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
                    FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
                    //Save Access token
                    auth.saveAuthData(auth.getAuthData()?.also {
                        it.accessToken  = baseResponse.response.access_token
                        it.refreshToken  = baseResponse.response.refreshToken
                    })

                } else {
                    logOut()
                    return
                }
            } else {
                logOut()
                return
            }

        } else {
            logOut()
            return
        }
    }else {
        logOut()
        return
    }
}

/*val refreshResponse: Response<LoginResponse> = callRefresh.execute()
if (refreshResponse.code() == 200){
    baseResponse = refreshResponse.body() as LoginResponse
    if (baseResponse.response !=null && baseResponse.status == "Success") {
        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"true")
        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
        FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
    }else{
        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"false")
        FirebaseAuth.getInstance().signOut()
        restartApp(NashmiApplication.instance!!)
        return
    }

}else{
    FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"false")
    return
}*/


