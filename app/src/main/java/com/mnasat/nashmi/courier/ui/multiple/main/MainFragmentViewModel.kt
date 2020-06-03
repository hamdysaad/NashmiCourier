package com.mnasat.nashmi.courier.ui.multiple.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.model.queue.OrderQueueResponse
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.service.SignalRService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel : ViewModel() {

    private var repo = MainFragmentRepo()

    val getDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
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
    val orderDismissLiveData = MutableLiveData<Boolean>()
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
        SignalRService.instance?.subscribe(SOCKET_ERROR, HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorMessage = infoObject!!.get("message").asString
            socketErrorLiveData.postValue(errorMessage)
        })
    }

    private fun listenToOrderCanceled() {
        SignalRService.instance?.subscribe(ORDERED_CANCELED, HubEventListener {
            isOrderCanceled.postValue(true)
        })
    }

    private fun listenCloseOrderBySystem() {
        SignalRService.instance?.subscribe(CLOSE_ORDER_BY_SYSTEM, HubEventListener {
            closeOrderBySystemResponse.postValue(true)
        })
    }

    private fun listenOrderStatus() {
        SignalRService.instance?.subscribe(ORDER_STATUS_UPDATED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            orderStatusResponse.postValue(statusObject!!)
        })
    }

    private fun listenToStoreCanceled() {
        SignalRService.instance?.subscribe(STORE_ORDER_CANCELED, HubEventListener {
            isStoreCanceled.postValue(true)
        })
    }

    private fun listenReceiveMessage() {
        SignalRService.instance?.subscribe(RECEIVE_MESSAGE, HubEventListener {
            receiveMessageResponse.postValue(true)
        })
    }

    private fun listenQueueList() {
        SignalRService.instance?.subscribe(RECEIVE_LIST_QUEUE, HubEventListener {
            val jsonArray = it!!.arguments[0].asJsonArray
            val queueList = Parser.getOrdersListQueueFromJson(jsonArray.toString())
            queueListLiveData.postValue(queueList)
        })
    }

    fun requestQueueList(filterType: Int = OrdersFilter.NEARBY) {
        val requestListQueueModel = RequestListQueueModel()
        requestListQueueModel.setIsHighestPrice(filterType == OrdersFilter.HIGHEST_PRICE)
        SignalRService.instance?.sendMessage(ORDER_LIST_QUEUE, requestListQueueModel)
    }

    private fun listenOrderReceived() {
        SignalRService.instance?.subscribe(RECEIVED_ORDER, HubEventListener {
            val jsonData = it!!.arguments[0].asJsonObject
            val orderState = Parser.getClientDataFromJson(jsonData.toString())
            orderReceivedLiveData.postValue(orderState)
        })
    }

    private fun listenDismissOrder() {
        SignalRService.instance?.subscribe(ORDERED_DISMISSED, HubEventListener {
            if (it!!.arguments[0] != null) {
                orderDismissLiveData.postValue(true)
            }
        })
    }

    private fun listenOrderDeclined() {
        SignalRService.instance?.subscribe(ORDER_DECLINED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            orderDeclinedLiveData.postValue(statusObject!!)
        })
    }

    private fun listenOrderManualAssigned() {
        SignalRService.instance?.subscribe(DRIVER_ACCEPTED_ORDER, HubEventListener {
            driverAcceptedOrderLiveData.postValue(true)
        })
    }

    private fun listenAddToQueue() {
        SignalRService.instance?.subscribe(ITEM_ADDED_TO_LIST_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
            val latitude = jsonObject.get("latitude").asDouble
            val longitude = jsonObject.get("longitude").asDouble
            addedToQueueLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))
        })
    }

    private fun listenAddToOrderQueue() {
        SignalRService.instance?.subscribe(ADD_TO_ORDER_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            Log.v("orderQueueTest", "ADD_TO_ORDER_QUEUE")
            val queueItem = Parser.getQueueItemFromJson(jsonObject!!)
            addToOrderQueueLiveData.postValue(queueItem)
        })
    }

    private fun listenAddToHitMap() {
        SignalRService.instance?.subscribe(ADD_TO_HIT_MAP, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
            val latitude = jsonObject.get("latitude").asDouble
            val longitude = jsonObject.get("longitude").asDouble
            addedToHeatMapLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))
        })
    }

    private fun listenRemoveFromQueue() {
        SignalRService.instance?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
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