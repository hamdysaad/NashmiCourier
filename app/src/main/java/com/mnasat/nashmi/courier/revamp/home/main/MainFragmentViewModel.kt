package com.mnasat.nashmi.courier.revamp.home.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.isActiveResponse.IsActiveResponse
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.model.queue.OrderQueueResponse
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.service.signalr.SignalRService


import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel(val signalRService: SignalRService , val repo : MainFragmentRepo ) : ViewModel() {

    val selectedTab = MutableLiveData<Int>()

    fun setSelectedTab(pos : Int){
        selectedTab.value = pos
    }



    val getDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val isDriverActiveLiveData = MutableLiveData<IsActiveResponse>()
    val isDriveActiveError = MutableLiveData<Int>()
    val getDriverStateLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    val runningOrdersLiveData = MutableLiveData<RunningOrdersResponse>()
    val orderQueueLiveData = MutableLiveData<List<QueueItem>>()
    val changeDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val getHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val errorMessage = MutableLiveData<String>()

    //socket observers
    val addedToQueueLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val addedToHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val socketErrorLiveData = MutableLiveData<String>()
    val removedFromQueueLiveData = MutableLiveData<String>()


    //On driver accept Order
    val driverAcceptedOrderLiveData = signalRService.driverAcceptedOrder



    val orderDeclinedLiveData = MutableLiveData<JsonObject>()
    val orderDismissLiveData = MutableLiveData<String>()
    val orderReceivedLiveData = MutableLiveData<Response>()
    val closeOrderBySystemResponse = signalRService.closeOrderBySystem
    val receiveMessageResponse = Transformations.map(signalRService.receiveMessage){
        true
    }
    val orderStatusResponse = MutableLiveData<JsonObject>()
    var isOrderCanceled = MutableLiveData<Boolean>()
    var isStoreCanceled = MutableLiveData<Boolean>()

    fun listenSocketMethods() {
        listenReceiveMessage()
        listenSocketError()
    }

    private fun listenSocketError() {
       signalRService.subscribe<JsonObject>(SOCKET_ERROR, Action1 {

            val errorMessage = it.get("message").asString
            socketErrorLiveData.postValue(errorMessage)
        })
    }


    private fun listenReceiveMessage() {

    /*   signalRService.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    receiveMessageResponse.postValue(true)
                })*/

    }
    fun requestQueueList(filterType: Int = OrdersFilter.NEARBY) {
        val requestListQueueModel = RequestListQueueModel()
        requestListQueueModel.setIsHighestPrice(filterType == OrdersFilter.HIGHEST_PRICE)
       signalRService.sendMessage(ORDER_LIST_QUEUE, requestListQueueModel)
    }

    fun getDriverStatus() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getDriverStatus()) {
                is APICallResult.Success<*> -> {
                    val driverStatusResponse = response.data as DriverStatusResponse
                    if (driverStatusResponse.response == null)
                        return@launch
                    getDriverStatusLiveData.postValue(driverStatusResponse)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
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


    fun changeDriverStatus(request: ChangeDriverStatusModel) {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.changeDriverStatus(request)) {
                is APICallResult.Success<*> -> {
                    val driverStatusResponse = response.data as DriverStatusResponse
                    if (driverStatusResponse.response == null)
                        return@launch
                    changeDriverStatusLiveData.postValue(driverStatusResponse)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }



    fun getOrderQueue(latitude: Double?, longitude: Double?, filter: Int = OrdersFilter.NEARBY) {
        viewModelScope.launch(Dispatchers.Main) {

            val highestPrice = (filter == OrdersFilter.HIGHEST_PRICE)
            when (val response = repo.getOrderQueue(latitude, longitude, highestPrice)) {
                is APICallResult.Success<*> -> {
                    val queueResponse = response.data as OrderQueueResponse
                    orderQueueLiveData.postValue(queueResponse.response)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

    fun getHeatPoint(latitude: Double, longitude: Double) {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getHeatPoint(latitude, longitude)) {
                is APICallResult.Success<*> -> {
                    val ordersHitMapResponse = response.data as OrdersHitMapResponse
                    if (ordersHitMapResponse.response == null)
                        return@launch

                    val ordersPoints = Parser.getListOfOrdersHitMap(ordersHitMapResponse)
                    if (ordersPoints.isEmpty())
                        return@launch

                    getHeatMapLiveData.postValue(ordersPoints)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

    fun refresh() {
        selectedTab.value = selectedTab.value
    }
}