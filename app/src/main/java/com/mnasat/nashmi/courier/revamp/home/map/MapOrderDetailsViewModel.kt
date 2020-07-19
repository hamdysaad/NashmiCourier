package com.mnasat.nashmi.courier.revamp.home.map

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.revamp.home.order_details.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService

class MapOrderDetailsViewModel(
        val orderRepo: OrderRepo,
        val orderProcess: OrderProcess,
        val signalRService: SignalRService) : ViewModel() {



    //On Order Dissmiss
    val orderDismissedSocket =  signalRService.orderDismissed

    //on Receive Order
    val receivedOrderSocket =  signalRService.receivedOrder

    //On driver accept Order
    val acceptOrderSocketInvokReq  = MutableLiveData<AcceptOrderSocketReq>()

    val driverAcceptedOrderLiveData = Transformations.switchMap(acceptOrderSocketInvokReq){
        orderRepo.acceptOrderSocket(it)
    }


    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder(orderModel: OrderModel, isFromQueue: Boolean) {

        acceptOrderSocketInvokReq.value = AcceptOrderSocketReq(orderModel , isFromQueue)

    }



}