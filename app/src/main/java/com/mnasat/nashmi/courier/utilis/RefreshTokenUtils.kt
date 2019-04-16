package com.mnasat.nashmi.courier.utilis

import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import retrofit2.Call
import retrofit2.Response


fun refreshToken() {
    var baseResponse: LoginResponse
    val refreshTokenModel = RefreshTokenModel()
    refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
    refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
    val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
    var refreshResponse: Response<LoginResponse> = callRefresh.execute()
    if (refreshResponse != null && refreshResponse.code() == 200){
        baseResponse = refreshResponse.body() as LoginResponse
        if (baseResponse.response !=null && baseResponse.status == "Success") {
            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"true")
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
        }else{
            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"false")
            restartApp(NashmiApplication.instance!!)
        }

    }else{
        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"false")
        return
    }

}
