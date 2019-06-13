package com.mnasat.nashmi.courier.ui.activity.verification

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerificationViewModel : ViewModel(){
    val profileInfo: MutableLiveData<ProfileResponse.ProfileInfo> = MutableLiveData()
    val TAG = VerificationViewModel::class.java.simpleName

    fun getUser(token: String) {
        //call Retrofit
        Log.d(TAG,"getProfileInfo is being called")
        val call: Call<ProfileResponse> = ApiManager().networkInterface.getProfile(/*"Bearer " + token*/)
        call.enqueue(object : Callback<ProfileResponse> {
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.d(TAG,"getProfileInfo failed")
            }
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    Log.d(TAG,"getProfileInfo success")
                    profileInfo.value = response.body()!!.response
                    Log.d(TAG,"response:"+response.body()!!.response)
                }
            }
        })
    }
}