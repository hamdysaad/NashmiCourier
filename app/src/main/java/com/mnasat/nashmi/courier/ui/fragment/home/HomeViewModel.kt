package com.mnasat.nashmi.courier.ui.fragment.home

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.generalConfiguration.GeneralConfigurationResponse
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.repo.remote.retrofit.dto.polygons.PolygonsResponse
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private var repo = HomeRepo()

    //api observers
    val getDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val changeDriverStatusLiveData = MutableLiveData<DriverStatusResponse>()
    val getPolygonsLiveData = MutableLiveData<PolygonsResponse>()
    val getDirectionLiveData = MutableLiveData<Direction>()
    val getGeneralConfigLiveData = MutableLiveData<GeneralConfigurationResponse>()
    val getHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val errorMessage = MutableLiveData<String>()

    //socket observers
    val addedToQueueLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val removedFromQueueLiveData = MutableLiveData<String>()
    val manualAssignLiveData = MutableLiveData<Boolean>()
    val orderDeclinedLiveData = MutableLiveData<JsonObject>()
    val orderDismissLiveData = MutableLiveData<Boolean>()
    val orderReceivedLiveData = MutableLiveData<Response>()

    fun listenSocketMethods() {
        listenAddToQueue()
        listenRemoveFromQueue()
        listenOrderDeclined()
        listenOrderManualAssigned()
        listenDismissOrder()
        listenOrderManualAssigned()
        listenOrderReceived()
    }

    private fun listenOrderReceived() {
        SocketService.instance?.subscribe(RECEIVED_ORDER, HubEventListener {
            if (it.arguments.isNullOrEmpty())
                return@HubEventListener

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

    fun getPolygonsGeometry() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getPolygonsGeometryAsync()) {
                is APICallResult.Success<*> -> {
                    val polygonsResponse = response.data as PolygonsResponse
                    if (polygonsResponse.response == null)
                        return@launch
                    getPolygonsLiveData.postValue(polygonsResponse)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

    fun getGeneralConfiguration() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getGeneralConfiguration()) {
                is APICallResult.Success<*> -> {
                    val generalConfigurationResponse = response.data as GeneralConfigurationResponse
                    if (generalConfigurationResponse.response == null)
                        return@launch
                    getGeneralConfigLiveData.postValue(generalConfigurationResponse)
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


}