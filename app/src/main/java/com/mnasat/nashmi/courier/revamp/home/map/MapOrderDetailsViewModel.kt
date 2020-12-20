package com.mnasat.nashmi.courier.revamp.home.map

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.revamp.home.order_details.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.utilis.Parser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MapOrderDetailsViewModel(
        val orderRepo: OrderRepo,
        val orderProcess: OrderProcess,
        val repo : MainFragmentRepo,
        val signalRService: SignalRService) : ViewModel() {



    var orderModel: OrderModel? = null

    val getHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()

    val errorMessage = MutableLiveData<String>()


    //On Order Dissmiss
    val orderDismissedSocket =  signalRService.orderDismissed

    //storeOrderCanceled
    val isStoreCanceled = signalRService.storeOrderCanceled

    //itemAddedToListQueue
   // val orderDeclinedLiveData = signalRService.itemAddedToListQueue

    //removeOrderFromListQueue
    val removedFromQueueLiveData = signalRService.removeOrderFromListQueue

    //addToHitMap
    val addedToHeatMapLiveData =  signalRService.addToHitMap

    //on Receive Order
    private val receivedOrderSocket =  signalRService.receivedOrder

    val receivedOrderLiveData = Transformations.map(receivedOrderSocket){
        orderModel = it
        it
    }

    //On driver accept Order
    val acceptOrderSocketInvokReq  = MutableLiveData<AcceptOrderSocketReq?>()

    val driverAcceptedOrderLiveData = Transformations.switchMap(acceptOrderSocketInvokReq){
        it ?: return@switchMap MutableLiveData<Resource<String?>>(null)
        orderRepo.acceptOrderSocket(it)
    }

    //get Order details
    val orderDetailsLD  = MutableLiveData<String>()

    val orderDetailsRes = Transformations.switchMap(orderDetailsLD){
        orderRepo.callGerOrderDetails(it)
    }

    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder(orderModel: OrderModel, isFromQueue: Boolean) {
        acceptOrderSocketInvokReq.value = AcceptOrderSocketReq(orderModel , isFromQueue)

    }

    fun reset() {
        orderDismissedSocket.value = null
        isStoreCanceled.value = null
        //orderDeclinedLiveData.value = null
        removedFromQueueLiveData.value = null
        addedToHeatMapLiveData.value = null
        receivedOrderSocket.value = null
        acceptOrderSocketInvokReq.value = null


    }

    fun onDismissOrder() {
        orderModel = null

        orderDismissedSocket.value = null
        isStoreCanceled.value = null
        //orderDeclinedLiveData.value = null
        removedFromQueueLiveData.value = null
        addedToHeatMapLiveData.value = null
        receivedOrderSocket.value = null
        acceptOrderSocketInvokReq.value = null
    }

    fun reacceptOrder() {
        acceptOrderSocketInvokReq.value.let {
            acceptOrderSocketInvokReq.value = it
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


    fun getOrderDetails(id: String) {
        orderDetailsLD.value = id
    }

}