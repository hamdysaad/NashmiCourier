package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RunningOrderVM(signalRService: SignalRService ,  val repo : MainFragmentRepo)  : ViewModel(){



    val runningOrdersLiveData = MutableLiveData<RunningOrdersResponse>()
    val errorMessage = MutableLiveData<String>()

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem

    val orderCanceled = signalRService.orderedCanceled

    fun getRunningOrders() {

        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getRunningOrders()) {
                is APICallResult.Success<*> -> {
                    val responseBody = response.data as RunningOrdersResponse
                    runningOrdersLiveData.postValue(responseBody)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

}