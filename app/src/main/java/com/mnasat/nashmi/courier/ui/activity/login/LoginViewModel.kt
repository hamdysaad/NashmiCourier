package com.mnasat.nashmi.courier.ui.activity.login

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.DEVICE_TYPE
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_TYPE
import com.mnasat.nashmi.courier.utilis.default
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LoginViewModel : ViewModel() {

    val tokenMutableLiveData = MutableLiveData<String>().default("Initial value!")
    val refreshTokenMutableLiveData = MutableLiveData<String>().default("Initial value!")

    val isLogin = MutableLiveData<String>()
    val status = MutableLiveData<String>()
    val isFCMTokenSent = MutableLiveData<Boolean>()
    val isComplete = MutableLiveData<Boolean>()
    val isActivated = MutableLiveData<Boolean>()
    val isSuspended = MutableLiveData<Boolean>()
    val observableLoginResponse = MutableLiveData<LoginResponse>()


    fun addUser(user: User) {

        //set parameters will  passed to backend
        val loginRequest = LoginRequest()
        loginRequest.phoneNumber = user.phoneNumber
        loginRequest.userType = USER_TYPE
        loginRequest.deviceType = DEVICE_TYPE
        loginRequest.fcmToken = user.deviceId


        //call retrofit
       /* val service: UserAPI = RetrofitClient.instance!!.create(UserAPI::class.java)
        val call: Call<LoginResponse> = service.login(loginRequest)*/


        val call: Call<LoginResponse> = ApiManager().networkInterface.login(loginRequest)
        call.enqueue(object : Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.body() != null) {
                    val loginResponse: LoginResponse = response.body()!!

                    if (loginResponse.response != null)
                        Log.d("LoginViewModel", "response: " + loginResponse?.response?.isComplete)
                    Log.d("LoginViewModel", "fcmToken: " + loginRequest.fcmToken)
                    //case response fail display error message from backend
                    if (loginResponse.status == "Failure") {
                        Log.e("LoginTag", loginResponse.message)
                        status.value = loginResponse.status
                        isLogin.value = loginResponse.message
                        isFCMTokenSent.value = false

                        return
                    }

                    //update token and it will update ui
                    tokenMutableLiveData.value = loginResponse.response.access_token
                    Log.d("LoginViewModel", "access token: " + loginResponse.response.access_token)

                    refreshTokenMutableLiveData.value = loginResponse.response.refreshToken
                    Log.d("LoginViewModel", "refresh token: " + loginResponse.response.refreshToken)

                    isLogin.value = loginResponse.message
                    observableLoginResponse.value = loginResponse
                    isFCMTokenSent.value = true
                    isComplete.value = loginResponse.response.isComplete
                    isActivated.value = loginResponse.response.isActivated
                    isSuspended.value = loginResponse.response.isSuspended

                }
            }
        })

    }

}