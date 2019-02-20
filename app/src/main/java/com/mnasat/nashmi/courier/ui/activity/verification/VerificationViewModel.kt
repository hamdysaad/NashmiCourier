package com.mnasat.nashmi.courier.ui.activity.verification

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerificationViewModel : ViewModel(){
    val profileInfo: MutableLiveData<ProfileResponse.ProfileInfo> = MutableLiveData()


    fun getUser(token: String) {

        //call Retrofit
        val service = RetrofitClient.instance!!.create(UserAPI::class.java)
        val call: Call<ProfileResponse> = service.getProfile("Bearer " + token)
        call.enqueue(object : Callback<ProfileResponse> {
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
            }

            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    profileInfo.value = response.body()!!.response
                }
            }


        })
    }
}