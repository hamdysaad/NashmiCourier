package com.mnasat.nashmi.courier.presentation.premiumProgram

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GetCityResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GetGovernmentResponse
import kotlinx.coroutines.launch

class PremiumProgramVM(val repo: PremiumProgramRepo) : ViewModel() {

    fun getGovernment(callback: (Resource<GetGovernmentResponse>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(repo.getGovernment())
        }
    }

    fun getCities(governmentId: Int,callback: (Resource<GetCityResponse>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(repo.getCities(governmentId))
        }
    }

}