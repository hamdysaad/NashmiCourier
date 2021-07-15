package com.mnasat.nashmi.courier.presentation.shagardicourierpending


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.source.repositries.SplashScreenRepository
import com.mnasat.nashmi.courier.domain.models.requests.CheckSessionRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetCheckSessionResponse
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.koin.core.KoinComponent
import org.koin.core.inject
import retrofit2.Response

class PendingActivityViewModel(val splashRepo: SplashScreenRepository) : ViewModel(),
    KoinComponent {

    val auth by inject<Auth>()

    var driverActivateResponse = MutableLiveData<Resource<LoginResponse>>()


    fun getDriverActivationState() {
        driverActivateResponse.postValue(Resource(status = Status.LOADING))
        viewModelScope.launch(Dispatchers.IO) {
            val activateStatuesResponse = splashRepo.getDriverActivationStateAsync().await()
            if (activateStatuesResponse.status.equals(STATUS_SUCCESS, true))
                driverActivateResponse.postValue(
                    Resource(
                        status = Status.SUCCESS,
                        data = activateStatuesResponse.response
                    )
                )

        }
    }


    suspend fun checkSession(): Response<GetCheckSessionResponse> {
        val request = CheckSessionRequest()
        request.refreshToken = auth.getRefreshToken() ?: ""
        return withTimeout(TIMEOUT) {
            ApiManager().networkInterface.checkSessionAsync(request).await()
        }
    }

}