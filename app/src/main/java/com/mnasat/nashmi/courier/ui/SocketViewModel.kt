package com.mnasat.nashmi.courier.ui

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.isActiveResponse.IsActiveResponse
import com.mnasat.nashmi.courier.model.list_queue.RequestListQueueModel
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.ORDER_LIST_QUEUE
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.utilis.DISALLOWED_OPERATION
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.Parser
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Job

class SocketViewModel : ViewModel() {

    //socket observers
    val addedToQueueLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val addedToHeatMapLiveData = MutableLiveData<MutableMap<String, LatLng>>()
    val socketErrorLiveData = MutableLiveData<Int>()
    val removedFromQueueLiveData = MutableLiveData<String>()
    val driverAcceptedOrderLiveData = MutableLiveData<Boolean>()
    val orderDeclinedLiveData = MutableLiveData<JsonObject>()
    val orderDismissLiveData = MutableLiveData<String>()
    val orderReceivedLiveData = MutableLiveData<Response>()
    val closeOrderBySystemResponse = MutableLiveData<Boolean>()
    val queueListLiveData = MutableLiveData<ArrayList<Response>>()
    val addToOrderQueueLiveData = MutableLiveData<QueueItem>()
    val receiveMessageResponse = MutableLiveData<String>()
    val orderStatusResponse = MutableLiveData<JsonObject>()
    var isOrderCanceled = MutableLiveData<String>()
    var isStoreCanceled = MutableLiveData<Boolean>()
    val userOrderDeliveredConfirmation = MutableLiveData<Boolean>()
    val userConfirmation = MutableLiveData<String>()
    val userOrderPaymentTypeUpdated = MutableLiveData<JsonObject>()
    val userOrderPaidConfirmation = MutableLiveData<Boolean>()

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
        listenUserOrderPaidConfirmation()
        listenUserOrderDeliveredConfirmation()
        listenUserOrderPaymentTypeUpdated()

    }
    fun listenUserOrderDeliveredConfirmation() {

        SignalRService.instance?.userOrderDeliveredConfirmation!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    if (FastSave.getInstance().getString(ORDER_ID, "").equals(it.get("orderId").asString))
                        userOrderDeliveredConfirmation.postValue(true)
                })

    }



    fun listenUserOrderPaymentTypeUpdated() {

        SignalRService.instance?.userOrderPaymentTypeUpdated!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({

                    userOrderPaymentTypeUpdated.postValue(it)

                })

    }


    fun listenUserOrderPaidConfirmation() {

        SignalRService.instance?.userOrderPaidConfirmation!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    if (FastSave.getInstance().getString(ORDER_ID, "").equals(it.get("orderId").asString))
                        userOrderPaidConfirmation.postValue(true)

                })

    }

    private fun listenSocketError() {
        SignalRService.instance?.socketError!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val errorType = it.get("errorType").asInt
                    val message = it.get("message").asString
                    if (errorType == DISALLOWED_OPERATION) {
                        socketErrorLiveData.postValue(errorType)
                    }
                })
    }

    fun listenToOrderCanceled() {
        SignalRService.instance?.orderedCanceled!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
//                    if (it != null) {
                    isOrderCanceled.postValue(it.toString())
//                    }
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

    fun listenReceiveMessage() {

        SignalRService.instance?.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    receiveMessageResponse.postValue(it.get("orderId").asString)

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
}