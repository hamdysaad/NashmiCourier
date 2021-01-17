package com.mnasat.nashmi.courier.ui.activity.completeprofile

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.completeProfile.model.regions.RegionResponse
import base.shgardi.basestructure.base.authentication.completeProfile.model.regions.RegionsBaseResponse
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.data.User
import com.mnasat.nashmi.courier.model.complete_profile.CompleteProfileResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.utilis.*
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketTimeoutException

class CompleteProfileViewModel : ViewModel(), KoinComponent {

    val auth: Auth by inject()

    var repository: CompleteProfileRepo? = null

    var counter = 0
    val state = MutableLiveData<String>().default(OBSERVALABL_INITIAL_VALUE)
    val message = MutableLiveData<String>()
    var regionListResponse = MutableLiveData<List<RegionResponse>>()

    init {
        repository = CompleteProfileRepo().instance
    }

    fun getRegions(): MutableLiveData<List<RegionResponse>> {
        repository!!.getRegions(object : ResponseListener {
            override fun onFailure() {

            }

            override fun onSuccess(response: Response<*>) {
                var regionsBaseResponse = response.body() as RegionsBaseResponse
                regionListResponse.postValue(regionsBaseResponse.response)
            }

            override fun onFailure(response: Response<*>) {

            }
        })
        return regionListResponse
    }

    fun callUserCompleteProfile(user: User) {
        val req = CompleteProfileRequest()
        req.fullName = user.name
        req.email = user.email
        req.gender = user.gender
        req.profilePicture = user.profilePicture
        req.nationalIdPicture = user.nationalIdPicture
        req.nationalId = user.nationalId
        req.areaId = user.areaId.toString()
        req.cityId = user.cityId.toString()
        req.licenseNumberPicture = user.licenseNumberPicture
        val call: Call<CompleteProfileResponse> = ApiManager().networkInterface.completeProfile(req/*,"Bearer "+ FastSave.getInstance().getString(USER_ACCESS_TOKEN,"")*/)
        call.enqueue(object : Callback<CompleteProfileResponse> {
            override fun onFailure(call: Call<CompleteProfileResponse>, t: Throwable) {
                t.printStackTrace()
                if (t is SocketTimeoutException) {
                    message.value = "Slow internet connection"
                } else {
                    message.value = t.toString()
                }

            }

            override fun onResponse(call: Call<CompleteProfileResponse>, response: Response<CompleteProfileResponse>) {

                //https status error
                if (!response.isSuccessful && (response.code() == 401 || response.code() == 400) && counter < 2) {
                    counter++

                    callUserCompleteProfile(user)
                    return
                } else if (!response.isSuccessful) {
                    message.value = response.code().toString() + " " + response.message()
                    Log.v("Error code 400", response.errorBody()!!.string())
                    return
                }

                //parse response
                val baseResponse: CompleteProfileResponse = response.body()!!
                if (baseResponse.status == "Success") {

                    //Save Access token
                    auth.saveAuthData(auth.getAuthData()?.also {
                        it.accessToken = baseResponse.response.accessToken
                        it.refreshToken = baseResponse.response.refreshToken
                    })

                    FastSave.getInstance().saveString(USER_ACCESS_TOKEN, baseResponse.response.accessToken)
                    FastSave.getInstance().saveString(REFRESH_TOKEN, baseResponse.response.refreshToken)
                    FastSave.getInstance().saveBoolean(IS_PROFILE_COMPLETED, true)

                    //Save Access token
                    auth.saveAuthData(auth.getAuthData()?.also {
                        it.accessToken = baseResponse.response.accessToken
                        it.refreshToken = baseResponse.response.refreshToken
                    })


                }
                state.value = baseResponse.status
                message.value = baseResponse.message

            }

        })
    }

    override fun onCleared() {
        super.onCleared()
        repository?.clearDisposables()
    }

}