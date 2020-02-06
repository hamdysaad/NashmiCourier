package com.mnasat.nashmi.courier.ui.compensation.list

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.model.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.model.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.bean.OrderItem
import com.mnasat.nashmi.courier.ui.compensation.bean.Question
import com.mnasat.nashmi.courier.ui.compensation.repo.CompensationRepo
import com.mnasat.nashmi.courier.utilis.Parser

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
                    compensations.reverse()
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