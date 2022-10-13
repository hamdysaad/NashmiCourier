package com.mnasat.nashmi.courier.presentation.compensation.compensationlist

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.CompensationRepo
import com.mnasat.nashmi.courier.domain.models.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompensationListViewModel @Inject constructor(
    private val repo: CompensationRepo
) : ViewModel() {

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