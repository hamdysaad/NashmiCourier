package com.mnasat.nashmi.courier.ui.fragment.personalprofile

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.model.complete_profile.CompleteProfileResponse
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
    val completeProfileResponse: MutableLiveData<CompleteProfileResponse> = MutableLiveData()
    private var profileInfo: ProfileResponse.ProfileInfo? = null
    val failureMessage = MutableLiveData<String>()
    val status = MutableLiveData<String>()


    fun updateUser(profileInfo: ProfileResponse.ProfileInfo) {
        this.profileInfo = profileInfo
        //call Retrofit
        val call: Call<CompleteProfileResponse> = ApiManager().networkInterface.updateProfile(profileInfo)
        call.enqueue(object : Callback<CompleteProfileResponse> {
            override fun onFailure(call: Call<CompleteProfileResponse>, t: Throwable) {
            }

            override fun onResponse(call: Call<CompleteProfileResponse>, response: Response<CompleteProfileResponse>) {


                val updateStatusResponse = response.body()
                status.value = updateStatusResponse?.status

                if (response.raw().code() == 200) {
                    completeProfileResponse.value = response.body()
                }
            }


        })
    }
}