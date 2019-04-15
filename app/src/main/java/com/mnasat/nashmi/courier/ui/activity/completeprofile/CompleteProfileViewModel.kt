package com.mnasat.nashmi.courier.ui.activity.completeprofile

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.complete_profile.CompleteProfileResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.RegionResponse
import com.mnasat.nashmi.courier.utilis.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.default
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException

class CompleteProfileViewModel : ViewModel() ,ResponseListener{
    override fun onSuccess(response: Response<*>) {
        regionListResponse.postValue(response.body() as List<RegionResponse>)
    }

    override fun onFailure(response: Response<*>) {
    }



    var repository :CompleteProfileRepo? =null

    var counter = 0
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var regionListResponse = MutableLiveData<List<RegionResponse>>()

    init {
        repository = CompleteProfileRepo().instance
    }

    fun getRegions(): MutableLiveData<List<RegionResponse>> {
        repository!!.getRegions(this)
        return regionListResponse
    }

    fun callUserCompleteProfile(user: User) {

        val req = CompleteProfileRequest()
        req.fullName = user.name
        req.email = user.email
        req.gender = user.gender
        req.profilePicture = user.profilePicture
        req.nationalIdPicture = user.nationalIdPicture
        val call: Call<CompleteProfileResponse> = ApiManager().networkInterface.completeProfile(req/*,"Bearer "+ FastSave.getInstance().getString(USER_ACCESS_TOKEN,"")*/)
        call.enqueue(object : Callback<CompleteProfileResponse> {
            override fun onFailure(call: Call<CompleteProfileResponse>, t: Throwable) {
                t.printStackTrace()
                if (t is SocketTimeoutException){
                    message.value = "Slow internet connection"
                }else {
                    message.value = t.toString()
                }

            }

            override fun onResponse(call: Call<CompleteProfileResponse>, response: Response<CompleteProfileResponse>) {

                //https status error
                if (!response.isSuccessful && (response.code() == 401 ||  response.code() == 400) && counter < 2) {
                    counter++

                    callUserCompleteProfile(user)
                    return
                }else if (!response.isSuccessful ){
                    message.value = response.code().toString() + " " + response.message()
                    Log.v("Error code 400",response.errorBody()!!.string())
                    return
                }


                //parse response
                val baseResponse: CompleteProfileResponse = response.body()!!
                if (baseResponse.status == "Success") {
                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.accessToken)
                    FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
                }
                state.value = baseResponse.status
                message.value = baseResponse.message

            }

        })
    }

    override fun onCleared() {
        super.onCleared()
    }

}