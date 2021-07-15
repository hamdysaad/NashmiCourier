package com.mnasat.nashmi.courier.presentation.compensation.compensationlist

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.data.source.repositries.CompensationRepo
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.launch
import java.util.ArrayList

class CompensationListViewModel : ViewModel() {


    private var repo = CompensationRepo()

    internal val listLiveData = MutableLiveData<ArrayList<CompensationItem>>()
    internal val hasNextPageLiveData = MutableLiveData<Boolean>()
    internal val errorSingleLiveEvent = MutableLiveData<Int>()


    fun getCompensationList(PageIndex: Int = 1, PageSize: Int = 10) {
        viewModelScope.launch {

            when (val response = repo.getCompensationList(PageIndex, PageSize)) {
                is APICallResult.Success<*> -> {
                    val res = response.data as CompensationListResponse?
                    val compensations = Parser.getCompensationsList(res)
                    listLiveData.postValue(compensations)
                    hasNextPageLiveData.postValue(res!!.response.hasNextPage)
                }

                is APICallResult.Error<*> -> {
                    errorSingleLiveEvent.postValue(response.toErrorMessage())
                }
            }
        }
    }


}