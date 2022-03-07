package com.mnasat.nashmi.courier.presentation.premiumProgram

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import kotlinx.coroutines.launch

class PremiumProgramVM(val repo: PremiumProgramRepo) : ViewModel() {

    fun getGovernment(callback: (Resource<Any>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(repo.getGovernment())
        }
    }

    fun getGuaranteeConfiguration(callback: (Resource<Any>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(repo.getGuaranteeConfiguration())
        }
    }

}