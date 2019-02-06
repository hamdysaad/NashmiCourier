package com.mnasat.nashmi.courier.ui.activity.login

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.DEVICE_TYPE
import com.mnasat.nashmi.courier.utilis.USER_TYPE
import com.mnasat.nashmi.courier.utilis.default
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LoginViewModel : ViewModel() {

    val tokenMutableLiveData = MutableLiveData<String>().default("Initial value!")


    fun addUser(user: User) {

        //set parameters will  passed to backend
        val loginRequest = LoginRequest()
        loginRequest.phoneNumber = user.phoneNumber
        loginRequest.userType = USER_TYPE
        loginRequest.deviceType = DEVICE_TYPE
        loginRequest.deviceId = user.deviceId


        //call retrofit
        val service: UserAPI = RetrofitClient.instance!!.create(UserAPI::class.java)
        val call: Call<LoginResponse> = service.login(loginRequest)
        call.enqueue(object : Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {

            }

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.body() != null) {
                    val loginResponse: LoginResponse = response.body()!!

                    //case response fail display error message from backend
                    if (loginResponse.status == "Failure") {
                        Log.e("LoginTag", loginResponse.message)
                        return
                    }
                    
                    //update token and it will update ui
                    tokenMutableLiveData.value = loginResponse.response.access_token

                }
            }
        })

    }

}