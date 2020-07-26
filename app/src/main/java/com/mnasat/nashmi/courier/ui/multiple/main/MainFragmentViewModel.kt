package com.mnasat.nashmi.courier.ui.multiple.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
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
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import rx.Scheduler

class MainFragmentViewModel : ViewModel() {

    private var repo = MainFragmentRepo()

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
    val driverAcceptedOrderLiveData = MutableLiveData<Boolean>()
    val orderDeclinedLiveData = MutableLiveData<JsonObject>()
    val orderDismissLiveData = MutableLiveData<String>()
    val orderReceivedLiveData = MutableLiveData<Response>()
    val closeOrderBySystemResponse = MutableLiveData<Boolean>()
    val queueListLiveData = MutableLiveData<ArrayList<Response>>()
    val addToOrderQueueLiveData = MutableLiveData<QueueItem>()
    val receiveMessageResponse = MutableLiveData<Boolean>()
    val orderStatusResponse = MutableLiveData<JsonObject>()
    var isOrderCanceled = MutableLiveData<Boolean>()
    var isStoreCanceled = MutableLiveData<Boolean>()



    fun listenSocketMethods() {
        listenAddToQueue()
        listenRemoveFromQueue()
        listenOrderDeclined()
        listenOrderManualAssigned()
        listenDismissOrder()
        listenOrderManualAssigned()
        listenOrderReceived()

        listenQueueList()
        listenToStoreCanceled()
        listenReceiveMessage()
        listenToOrderCanceled()
        listenOrderStatus()
        listenCloseOrderBySystem()
        listenAddToOrderQueue()
        listenAddToHitMap()
        listenSocketError()


    }

    private fun listenSocketError() {
        SignalRService.instance?.socketError!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
            val errorMessage = it.get("message").asString
            socketErrorLiveData.postValue(errorMessage)
        })
    }

    private fun listenToOrderCanceled() {
        SignalRService.instance?.orderedCanceled!!.subscribeOn(Schedulers.trampoline())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    isOrderCanceled.postValue(true)
                })

    }

    private fun listenCloseOrderBySystem() {
        SignalRService.instance?.closeOrderBySystem!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    closeOrderBySystemResponse.postValue(true)

                })

    }

    private fun listenOrderStatus() {
        SignalRService.instance?.orderStatusUpdated!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    orderStatusResponse.postValue(it)

                })

    }

    private fun listenToStoreCanceled() {
        SignalRService.instance?.storeOrderCanceled!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    isStoreCanceled.postValue(true)

                })

    }

    private fun listenReceiveMessage() {

        SignalRService.instance?.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    receiveMessageResponse.postValue(true)
                })

    }

    private fun listenQueueList() {
        SignalRService.instance?.receiveListQueue!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val queueList = Parser.getOrdersListQueueFromJson(it.toString())
                    queueListLiveData.postValue(queueList)

                })

    }

    fun requestQueueList(filterType: Int = OrdersFilter.NEARBY) {
        val requestListQueueModel = RequestListQueueModel()
        requestListQueueModel.setIsHighestPrice(filterType == OrdersFilter.HIGHEST_PRICE)
        SignalRService.instance?.sendMessage(ORDER_LIST_QUEUE, requestListQueueModel)
    }

    private fun listenOrderReceived() {
        SignalRService.instance?.receivedOrder!!
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val orderState = Parser.getClientDataFromJson(it.toString())
                    orderReceivedLiveData.postValue(orderState)
                })

    }

    private fun listenDismissOrder() {
        SignalRService.instance?.orderDismissed!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    if (it != null) {
                        orderDismissLiveData.postValue(it)
                    }
                })
    }

    private fun listenOrderDeclined() {
        SignalRService.instance?.orderDecline!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    orderDeclinedLiveData.postValue(it)
                })
    }

    private fun listenOrderManualAssigned() {
        SignalRService.instance?.driverAcceptedOrder!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    driverAcceptedOrderLiveData.postValue(it)
                })

    }

    private fun listenAddToQueue() {

        SignalRService.instance?.itemAddedToListQueue!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val orderId = it.get("orderId").asString
                    val latitude = it.get("latitude").asDouble
                    val longitude = it.get("longitude").asDouble
                    addedToQueueLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))
                })

    }

    private fun listenAddToOrderQueue() {
        SignalRService.instance?.addToOrderQueue!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    Log.v("orderQueueTest", "ADD_TO_ORDER_QUEUE")
                    val queueItem = Parser.getQueueItemFromJson(it!!)
                    addToOrderQueueLiveData.postValue(queueItem)
                })

    }

    private fun listenAddToHitMap() {
        SignalRService.instance?.addToHitMap!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val orderId = it.get("orderId").asString
                    val latitude = it.get("latitude").asDouble
                    val longitude = it.get("longitude").asDouble
                    addedToHeatMapLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))

                })
    }

    private fun listenRemoveFromQueue() {
        SignalRService.instance?.removeOrderFromListQueue!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val orderId = it.get("orderId").asString
                    removedFromQueueLiveData.postValue(orderId)

                })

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

//    fun getDriverState(orderId:Int) {
//        viewModelScope.launch(Dispatchers.Main) {
//
//            when (val response = repo.getDriverState(orderId)) {
//                is APICallResult.Success<*> -> {
//                    val driverStateResponse = response.data as GetDriverOrderStatesResponse
//                    getDriverStateLiveData.postValue(driverStateResponse)
//                }
//
//                is APICallResult.Error<*> -> {
//                    errorMessage.postValue(response.toErrorMessage().toString())
//                }
//            }
//
//        }
//    }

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
}