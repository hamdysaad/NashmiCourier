package com.mnasat.nashmi.courier.ui.fragment.personalprofile

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PersonalProfileViewModel : ViewModel() {
    val profileInfo: MutableLiveData<ProfileResponse.ProfileInfo> = MutableLiveData()
    val responseMessage: MutableLiveData<String> = MutableLiveData()

    fun getUser(token: String) {
        //call Retrofit
        val call: Call<ProfileResponse> = ApiManager().networkInterface.getProfile(/*"Bearer " + token*/)
        call.enqueue(object : Callback<ProfileResponse> {
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                responseMessage.value = t.toString()
            }

            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    profileInfo.value = response.body()!!.response
                }
            }
        })
    }


    fun updateUser(profileInfo: ProfileResponse.ProfileInfo, token: String) {
        //call Retrofit
        val service = RetrofitClient.instance!!.create(UserAPI::class.java)
        val call: Call<BaseResponse> = service.updateProfile(profileInfo = profileInfo, authHeader = "Bearer " + token)
        call.enqueue(object : Callback<BaseResponse> {
            override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                responseMessage.value = t.toString()
            }

            override fun onResponse(call: Call<BaseResponse>, response: Response<BaseResponse>) =
                    if (response.isSuccessful) {
                        responseMessage.value = response.body()!!.message
                        FastSave.getInstance().saveString(USER_ACCESS_TOKEN,response.body()!!.accessToken)
                    } else {
                        responseMessage.value=response.message()
                    }
        })
    }
}