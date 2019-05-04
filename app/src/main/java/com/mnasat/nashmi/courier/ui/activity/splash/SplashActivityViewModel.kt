package com.mnasat.nashmi.courier.ui.activity.splash

import android.arch.lifecycle.ViewModel
import okhttp3.ResponseBody
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import retrofit2.Response


class SplashActivityViewModel : ViewModel(), ResponseListener {

    var repository: SplashScreenRepository? = null
    private var driverActivateResponse = MutableLiveData<LoginResponse>()
    public var statusCode = MutableLiveData<Int>()


    override fun onSuccess(response: Response<*>) {
        driverActivateResponse.postValue(response.body() as LoginResponse)
    }

    override fun onFailure(response: Response<*>) {
        if (response.body() !=null) {
            if ((response.body() as LoginResponse).status == "Failure") {
                statusCode.postValue(401)
                return
            }
            driverActivateResponse.postValue(response.body() as LoginResponse)
            statusCode.postValue(response.code())

        }else{

            statusCode.postValue(500)
        }

    }

    override fun onFailure() {
        statusCode.postValue(500)
    }

    init {
        repository = SplashScreenRepository().instance
    }

    fun getDriverActivationState(): MutableLiveData<LoginResponse> {
        repository!!.getDriverActivationState(this)
        return driverActivateResponse
    }


}