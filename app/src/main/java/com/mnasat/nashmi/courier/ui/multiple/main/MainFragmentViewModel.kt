package com.mnasat.nashmi.courier.ui.multiple.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.fragment.home.HomeRepo
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.utilis.Parser
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel : ViewModel() {

    private var repo = MainFragmentRepo()

    val getDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val changeDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val errorMessage = MutableLiveData<String>()

    //socket observers
    val addedToQueueLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val removedFromQueueLiveData = MutableLiveData<String>()
    val manualAssignLiveData = MutableLiveData<Boolean>()
    val orderDeclinedLiveData = MutableLiveData<JsonObject>()
    val orderDismissLiveData = MutableLiveData<Boolean>()
    val orderReceivedLiveData = MutableLiveData<Response>()
    val closeOrderBySystemResponse = MutableLiveData<Boolean>()
    val queueListLiveData = MutableLiveData<ArrayList<Response>>()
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
    }

    private fun listenToOrderCanceled() {
        SocketService.instance?.subscribe(ORDERED_CANCELED, HubEventListener {
            isOrderCanceled.postValue(true)
        })
    }

    private fun listenCloseOrderBySystem() {
        SocketService.instance?.subscribe(CLOSE_ORDER_BY_SYSTEM, HubEventListener {
            closeOrderBySystemResponse.postValue(true)
        })
    }

    private fun listenOrderStatus() {
        SocketService.instance?.subscribe(ORDER_STATUS_UPDATED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            orderStatusResponse.postValue(statusObject!!)
        })
    }

    private fun listenToStoreCanceled() {
        SocketService.instance?.subscribe(STORE_ORDER_CANCELED, HubEventListener {
            isStoreCanceled.postValue(true)
        })
    }

    private fun listenReceiveMessage() {
        SocketService.instance?.subscribe(RECEIVE_MESSAGE, HubEventListener {
            receiveMessageResponse.postValue(true)
        })
    }

    private fun listenQueueList() {
        SocketService.instance?.subscribe(RECEIVE_LIST_QUEUE, HubEventListener {
            val jsonArray = it!!.arguments[0].asJsonArray
            val queueList = Parser.getOrdersListQueueFromJson(jsonArray.toString())
            queueListLiveData.postValue(queueList)
        })
    }

    fun requestQueueList(filterType: Int) {
        val requestListQueueModel = RequestListQueueModel()
        requestListQueueModel.setIsHighestPrice(filterType == OrdersFilter.HIGHEST_PRICE)
        SocketService.instance?.sendMessage(ORDER_LIST_QUEUE, requestListQueueModel)
    }

    private fun listenOrderReceived() {
        SocketService.instance?.subscribe(RECEIVED_ORDER, HubEventListener {
            val jsonData = it!!.arguments[0].asJsonObject
            val orderState = Parser.getClientDataFromJson(jsonData.toString())
            orderReceivedLiveData.postValue(orderState)
        })
    }

    private fun listenDismissOrder() {
        SocketService.instance?.subscribe(ORDERED_DISMISSED, HubEventListener {
            if (it!!.arguments[0] != null) {
                orderDismissLiveData.postValue(true)
            }
        })
    }

    private fun listenOrderDeclined() {
        SocketService.instance?.subscribe(ORDER_DECLINED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            orderDeclinedLiveData.postValue(statusObject!!)
        })
    }

    private fun listenOrderManualAssigned() {
        SocketService.instance?.subscribe(DRIVER_ACCEPTED_ORDER, HubEventListener {
            manualAssignLiveData.postValue(true)
        })
    }

    private fun listenAddToQueue() {
        SocketService.instance?.subscribe(ITEM_ADDED_TO_LIST_QUEUE, HubEventListener {
            val jsonObject: JsonObject? = it!!.arguments[0].asJsonObject
            val orderId = jsonObject!!.get("orderId").asString
            val latitude = jsonObject.get("latitude").asDouble
            val longitude = jsonObject.get("longitude").asDouble
            addedToQueueLiveData.postValue(mutableMapOf(orderId to LatLng(latitude, longitude)))
        })
    }

    private fun listenRemoveFromQueue() {
        SocketService.instance?.subscribe(REMOVE_ORDER_FROM_LIST_QUEUE, HubEventListener {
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
}