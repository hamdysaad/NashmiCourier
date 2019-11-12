package com.mnasat.nashmi.courier.ui.activity.splash

import androidx.lifecycle.ViewModel
import okhttp3.ResponseBody
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import kotlinx.coroutines.withTimeout
import retrofit2.Response
import java.lang.RuntimeException


class SplashActivityViewModel : ViewModel(), ResponseListener {

    var repository: SplashScreenRepository? = null
    private var driverActivateResponse = MutableLiveData<LoginResponse>()
    public var statusCode = MutableLiveData<Int>()


    override fun onSuccess(response: Response<*>) {
        driverActivateResponse.postValue(response.body() as LoginResponse)
    }

    override fun onFailure(response: Response<*>) {
        if (response.body() != null) {
            if ((response.body() as LoginResponse).status == "Failure") {
                statusCode.postValue(401)
                return
            }
            driverActivateResponse.postValue(response.body() as LoginResponse)
            statusCode.postValue(response.code())

        } else {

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


    suspend fun checkSession(): Response<CheckSessionResponse> {
        val request = CheckSessionRequest()
        request.refreshToken = FastSave.getInstance().getString(REFRESH_TOKEN, "")
        return withTimeout(TIMEOUT) {
            ApiManager().networkInterface.checkSession(request).await()
        }
    }


    suspend fun getMinimumVersion(): String {

        return withTimeout(TIMEOUT) {
            ApiManager().networkInterface.getAppVersion().await().body()!!.response.minimumSupportVersion
        }
    }

    suspend fun getStoreVersion(): String {
        return withTimeout(TIMEOUT) {
            ApiManager().networkInterface.getAppVersion().await().body()!!.response.lastVersion
        }

    }

}