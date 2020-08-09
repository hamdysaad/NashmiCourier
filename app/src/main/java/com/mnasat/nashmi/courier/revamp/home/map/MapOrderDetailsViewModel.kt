package com.mnasat.nashmi.courier.revamp.home.map

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.revamp.home.order_details.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService

class MapOrderDetailsViewModel(
        val orderRepo: OrderRepo,
        val orderProcess: OrderProcess,
        val signalRService: SignalRService) : ViewModel() {



    var orderModel: OrderModel? = null

    val getHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()

    //On Order Dissmiss
    val orderDismissedSocket =  signalRService.orderDismissed

    //storeOrderCanceled
    val isStoreCanceled = signalRService.storeOrderCanceled

    //itemAddedToListQueue
    val orderDeclinedLiveData = signalRService.itemAddedToListQueue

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
        orderDeclinedLiveData.value = null
        removedFromQueueLiveData.value = null
        addedToHeatMapLiveData.value = null
        receivedOrderSocket.value = null
        acceptOrderSocketInvokReq.value = null


    }

    fun onDismissOrder() {
        orderModel = null

        orderDismissedSocket.value = null
        isStoreCanceled.value = null
        orderDeclinedLiveData.value = null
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


    fun getOrderDetails(id: String) {
        orderDetailsLD.value = id
    }

}