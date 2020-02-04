package com.mnasat.nashmi.courier.ui.compensation.details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.repo.CompensationRepo
import com.mnasat.nashmi.courier.utilis.Parser

import kotlinx.coroutines.launch
import java.util.ArrayList

class CompensationDetailsViewModel : ViewModel() {


    private var repo = CompensationRepo()

    internal val compensationLiveData = MutableLiveData<CompensationItem>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getCompensationDetails(id: String) {
        viewModelScope.launch {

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