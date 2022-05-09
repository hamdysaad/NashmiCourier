package com.mnasat.nashmi.courier.presentation.shagardicourierpending


import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.SplashScreenRepository
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject

class PendingActivityViewModel(val splashRepo: SplashScreenRepository) : ViewModel(),
    KoinComponent {

    val auth by inject<Auth>()

    var driverActivateResponse = MutableLiveData<Resource<LoginResponse>>()


    fun getDriverActivationState() {
        driverActivateResponse.postValue(Resource(status = Status.LOADING))
        viewModelScope.launch(Dispatchers.IO) {

            try {
                val activateStatuesResponse = splashRepo.getDriverActivationStateAsync().await()
                if (activateStatuesResponse.status.equals(STATUS_SUCCESS, true))
                    driverActivateResponse.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = activateStatuesResponse.response
                        )
                    )
            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }


}