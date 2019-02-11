package com.mnasat.nashmi.courier.ui.activity.completeprofile

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.utilis.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.utilis.default
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CompleteProfileViewModel : ViewModel() {
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)


    fun saveUserInfo(user: User) {

        //prepare date will pass to backend
        val req = CompleteProfileRequest()
        req.fullName = user.name
        req.email = user.email
        req.gender = user.gender
        req.profilePicture = user.profilePicture
        req.nationalIdPicture = user.nationalIdPicture


        //call Retrofit
//        val service = RetrofitClient.instance!!.create(UserAPI::class.java)
//        val call: Call<BaseResponse> = service.completeProfile(req, "Bearer " + user.token)
        val call: Call<BaseResponse> = ApiManager().networkInterface.completeProfile(req,"Bearer "+ user.token)
        call.enqueue(object : Callback<BaseResponse> {
            override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                t.printStackTrace()
                message.value=t.toString()

            }

            override fun onResponse(call: Call<BaseResponse>, response: Response<BaseResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    return
                }

                //parse response
                val baseResponse: BaseResponse = response.body()!!
                state.value = baseResponse.status
                message.value = baseResponse.message

            }

        })
    }


}