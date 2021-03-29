package com.mnasat.nashmi.courier.ui.activity.splash

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.auth.Auth
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.utilis.REFRESH_TOKEN
import com.mnasat.nashmi.courier.utilis.TIMEOUT
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import kotlinx.coroutines.withTimeout
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response
import java.lang.Exception


class SplashActivityViewModel : ViewModel(), ResponseListener , KoinComponent {

    val auth by inject<Auth>()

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
        request.refreshToken = auth.getRefreshToken() ?: ""
        return withTimeout(TIMEOUT) {
            ApiManager().networkInterface.checkSession(request).await()
        }
    }



   /* suspend fun getVersion(): com.mnasat.nashmi.courier.enhance_auth.splash.appVersion.Response? {
        return withTimeout(TIMEOUT) {

            try {
                ApiManager().networkInterface.getAppVersion().await().body()!!.response
            }catch (ex : Exception){
                null
            }
        }

    }*/

}