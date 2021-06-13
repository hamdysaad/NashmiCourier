package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.DriverOrderResponse
import com.mnasat.nashmi.courier.model.isActiveResponse.IsActiveResponse
import com.mnasat.nashmi.courier.model.queue.OrderQueueResponse
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.base.signalr.SignalRService


import com.mnasat.nashmi.courier.presentation.models.SelectedTabModel
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_ERROR

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel(val signalRService: SignalRService, val repo : MainFragmentRepo, val orderProcess: OrderProcess) : ViewModel() {

    val selectedTab = MutableLiveData<SelectedTabModel>()

    fun setSelectedTab(pos : Int){
        selectedTab.value = SelectedTabModel(pos)
    }
    val isDriverActiveLiveData = MutableLiveData<IsActiveResponse>()
    val isDriveActiveError = MutableLiveData<Int>()
    val orderQueueLiveData = MutableLiveData<List<QueueItem>?>()


    val errorMessage = MutableLiveData<String>()

    //socket observers
    val socketErrorLiveData = MutableLiveData<String>()


    val orderReceivedLiveData = MutableLiveData<DriverOrderResponse>()

    val orderStatusResponse = MutableLiveData<JsonObject>()
    var isOrderCanceled = MutableLiveData<Boolean>()

    fun listenSocketMethods() {
        listenSocketError()
    }

    private fun listenSocketError() {
       signalRService.subscribe<JsonObject>(SOCKET_ERROR, Action1 {
            val errorMessage = it.get("message").asString
            socketErrorLiveData.postValue(errorMessage)
        })
    }

    fun isDriverActive() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.isDriverActive()) {
                is APICallResult.Success<*> -> {
                    isDriverActiveLiveData.postValue(response.data as IsActiveResponse)
                }

                is APICallResult.Error<*> -> {
                    isDriveActiveError.postValue(response.toErrorMessage())
                }
            }

        }
    }



    fun getOrderQueue(latitude: Double?, longitude: Double?, filter: Int = OrdersFilter.NEARBY) {
        viewModelScope.launch(Dispatchers.Main) {

            val highestPrice = (filter == OrdersFilter.HIGHEST_PRICE)
            when (val response = repo.getOrderQueue(latitude, longitude, highestPrice)) {
                is APICallResult.Success<*> -> {

                    val data =response.data
                    if( data is OrderQueueResponse){
                        orderQueueLiveData.postValue(data.response)
                    }else
                        orderQueueLiveData.postValue(null)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }


    fun refresh() {
        selectedTab.value = SelectedTabModel( selectedTab.value?.tab ?: 0)

    }
}