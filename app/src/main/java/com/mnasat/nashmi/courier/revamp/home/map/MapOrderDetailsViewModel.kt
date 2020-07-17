package com.mnasat.nashmi.courier.revamp.home.map

import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER_FROM_LIST_QUEUE

class MapOrderDetailsViewModel(
        val orderRepo: OrderRepo,
        val orderProcess: OrderProcess,
        val signalRService: SignalRService) : ViewModel() {



    //On Order Dissmiss
    val orderDismissedSocket =  signalRService.orderDismissed

    //on Receive Order
    val receivedOrderSocket =  signalRService.receivedOrder

    //On driver accept Order
    val driverAcceptedOrderLiveData =  signalRService.driverAcceptedOrder




    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder(orderModel: OrderModel, isFromQueue: Boolean) {


        val acceptModel = AcceptOrderModel().apply {
            orderId = orderModel.id
        }


        if (isFromQueue)
            SignalRService.getInstance()?.sendMessage(ACCEPT_ORDER_FROM_LIST_QUEUE, acceptModel)
        else
            SignalRService.getInstance()?.sendMessage(ACCEPT_ORDER, acceptModel)


        // save open selected order after accepted
//        FastSave.getInstance().saveString(ORDER_ID, acceptModel.orderId)
    }


}