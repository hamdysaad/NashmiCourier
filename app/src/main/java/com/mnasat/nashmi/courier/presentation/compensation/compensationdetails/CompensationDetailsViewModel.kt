package com.mnasat.nashmi.courier.presentation.compensation.compensationdetails

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.APICallResult
import com.mnasat.nashmi.courier.domain.models.compensation.details.CompensationDetailsResponse
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.data.repositories.repositries.CompensationRepo
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.launch

class CompensationDetailsViewModel : ViewModel() {


    private var repo = CompensationRepo()

    internal val compensationLiveData = MutableLiveData<CompensationItem>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getCompensationDetails(id: String) {
        viewModelScope.launch(Dispatchers.IO) {

            when (val response = repo.getCompensationDetails(id)) {
                is APICallResult.Success<*> -> {
                    val compensation = Parser.getCompensationDetails(response.data as CompensationDetailsResponse?)
                    compensationLiveData.postValue(compensation)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }


}