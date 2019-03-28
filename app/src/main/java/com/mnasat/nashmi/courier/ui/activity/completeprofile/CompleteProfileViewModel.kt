package com.mnasat.nashmi.courier.ui.activity.completeprofile

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.complete_profile.CompleteProfileResponse
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.RetrofitClient
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.UserAPI
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.OBSERVALABL_INITIAL_VALUE
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.default
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CompleteProfileViewModel : ViewModel() {
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()/*.default(OBSERVALABL_INITIAL_VALUE)*/


    fun saveUserInfo(user: User) {

        //prepare date will pass to backend


        val refreshTokenModel = RefreshTokenModel()
        refreshTokenModel.accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        refreshTokenModel.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
        val callRefresh: Call<LoginResponse> = ApiManager().networkInterface.refreshToken(refreshTokenModel/*,"Bearer "+ user.token*/)
        callRefresh.enqueue(object : Callback<LoginResponse> {
            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                t.printStackTrace()
                message.value = t.toString()

            }

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    return
                }
                //parse response
//                if ()
                val baseResponse: LoginResponse = response.body()!!

                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.access_token)
                    FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
                    callUserCompleteProfile(user)



            }

        })

        //call Retrofit

    }

    fun callUserCompleteProfile(user: User) {

        val req = CompleteProfileRequest()
        req.fullName = user.name
        req.email = user.email
        req.gender = user.gender
        req.profilePicture = user.profilePicture
        req.nationalIdPicture = user.nationalIdPicture
        val call: Call<CompleteProfileResponse> = ApiManager().networkInterface.completeProfile(req/*,"Bearer "+ user.token*/)
        call.enqueue(object : Callback<CompleteProfileResponse> {
            override fun onFailure(call: Call<CompleteProfileResponse>, t: Throwable) {
                t.printStackTrace()
                message.value = t.toString()

            }

            override fun onResponse(call: Call<CompleteProfileResponse>, response: Response<CompleteProfileResponse>) {

                //https status error
                if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    return
                }

                //parse response
                val baseResponse: CompleteProfileResponse = response.body()!!
                if (baseResponse.status == "Success") {
                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.accessToken)
                }
                state.value = baseResponse.status
                message.value = baseResponse.message

            }

        })
    }


}