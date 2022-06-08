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

}