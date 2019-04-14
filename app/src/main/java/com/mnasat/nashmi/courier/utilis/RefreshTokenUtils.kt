package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.content.Intent
import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException
import android.support.v4.content.ContextCompat.startActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity



/*fun refreshToken() {


    var baseResponse = LoginResponse()
    val refreshTokenModel = RefreshTokenModel()
    refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
    refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
    val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
   *//* var refreshResponse: Response<LoginResponse> = callRefresh.execute()
     if (refreshResponse != null && refreshResponse.code() == 200){
         baseResponse = refreshResponse.body() as LoginResponse
         FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
         FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
     }*//*

    callRefresh.enqueue(object : Callback<LoginResponse> {
        override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
            t.printStackTrace()
        }
        override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {

            //https status error
            if (!response.isSuccessful) {
                return
            }
            baseResponse = response.body()!!
            if (baseResponse.response !=null) {
                FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
                FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
            }

        }

    })


}*/


fun refreshToken() {
    var baseResponse: LoginResponse
    val refreshTokenModel = RefreshTokenModel()
    refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
    refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
    val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel)
    var refreshResponse: Response<LoginResponse> = callRefresh.execute()
    if (refreshResponse != null && refreshResponse.code() == 200){
        baseResponse = refreshResponse.body() as LoginResponse
        if (baseResponse.response !=null) {
            FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"true")
            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
            FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
        }

    }else{
        FastSave.getInstance().saveString(IS_TOKEN_REFRESHED,"false")
        return
    }
    /*else if(refreshResponse !=null && refreshResponse.code() == 401){
        val intent = Intent(this@MainActivity.getApplicationContext(), LoginActivity::class.java)
        startActivity(intent)
        finish()
    }*/

}
