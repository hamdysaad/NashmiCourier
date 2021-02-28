package com.mnasat.nashmi.courier.revamp.order.order_process

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.revamp.order.OrderItemModel
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.MessageChatBadge
import com.mnasat.nashmi.courier.utilis.Parser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response
import timber.log.Timber


class OrderProcessViewModel(val orderRepo: OrderRepo, val orderProcess: OrderProcess) : ViewModel() {


    val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()

    val messageBadgesCount = MutableLiveData<MessageChatBadge>()


    val signalRService = orderProcess.signalRService

    val orderStatusUpdateListener = signalRService.orderStatusUpdated

    var orderModel: OrderModel? = null

    val invoiceIssued = signalRService.invoiceIssued
    val orderDropOffUpdated = signalRService.orderDropOffUpdated


    val orderRefreshLivedata = orderProcess.orderRefreshLivedata

    //Start Cancel Order livedata
    val cancelOrderReqLivedata = MutableLiveData<CancelOrderModel>()

    val cancelOrderBySocket = Transformations.switchMap(cancelOrderReqLivedata) {
        orderProcess.cancelOrderBySocket(it)
    }
    //End Cancel Order livedata


    // Start invoke ShowU ser Confirmed
    val ShowUserConfirmedModelLD = MutableLiveData<ShowUserConfirmedModel>()

    val showUserConfirmedModelRes = Transformations.switchMap(ShowUserConfirmedModelLD) {
        orderRepo.showUserConfirmedMode(it)
    }
    //Start invoke ShowU ser Confirmed

    val orderProcessLivedata = MutableLiveData<OrderModel>()

    val orderStateChanged = Transformations.switchMap(orderProcessLivedata) {
        orderProcess.changeOrderState(it)
    }

    /*Initialize Order*/
    private val initializwOrderLivedata = MutableLiveData<String>()

    private val orderDetailsRes = Transformations.switchMap(initializwOrderLivedata) {
        orderRepo.callGerOrderDetails(it)
    }

    val initializeOrderRes = Transformations.map(orderDetailsRes) {
        Timber.e("status ${it.status}")

        if(it.status == Status.EMPTY){
            return@map orderProcess.initializeOrderProcess(Resource.Companion.error<OrderModel>(null))
        }

        orderModel = it.data
        it.data?.items?.forEach { orderItemModel: OrderItemModel ->
           orderItemModel.itemDetailsModel =  Parser.parseItemDetails(orderItemModel.itemDetail ?: "")
        }

        clearMessageChat()
        orderProcess.initializeOrderProcess(it)
    }

    val userOrderPaidConfirmation = orderProcess.orderPaidConfirmation
    val orderDeliveredConfirmation = orderProcess.orderDeliveredConfirmation


    val TAG = OrderProcessViewModel::class.java.simpleName

    var isOrderCanceled = signalRService.orderedCanceled
    var isStoreCanceled = signalRService.storeOrderCanceled
    var closeOrderBySystem = signalRService.closeOrderBySystem

    var orderProcessRepo = OrderProcessRepo()

    val receiveMessageResponse = signalRService.receiveMessage

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem


    private var myJob: Job? = null
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    var rateStatusCode = MutableLiveData<Int>()


    fun sendCancelReason(request: CancelOrderModel) {
        cancelOrderReqLivedata.value = request
    }


    fun rateUser(rateUserModel: RateUserModel) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderProcessRepo?.rateUser(rateUserModel, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    rateUserResponse = response.body() as RateUserResponse
                    observerRateResponse.postValue(rateUserResponse)
                    rateStatusCode.postValue(200)

                }

                override fun onFailure(response: Response<*>) {
                    if (response.body() != null) {
                        rateUserResponse = response.body() as RateUserResponse
                        observerRateResponse.postValue(rateUserResponse)

                    } else {
                        rateStatusCode.postValue(response.code())
                        if (response.code() != 401) {
                            observerRateResponse.postValue(rateUserResponse)
                        }
                    }
                    rateStatusCode.postValue(response.code())
                }

                override fun onFailure() {
                    rateStatusCode.postValue(500)
                }
            })
        }
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }

    fun changeState() {
        orderProcessLivedata.value = orderModel
    }

    fun initializeOrder(orderId: String) {
        Timber.e("orderid $orderId")

        if(initializwOrderLivedata.value != orderId){
            initializwOrderLivedata.value = orderId
        }
    }

    fun resubmitChangeOrderStatus() {
        orderProcessLivedata.value?.let {
            orderProcessLivedata.value = it

        }
    }

    fun finishOrder() {
        orderProcess.finishOrder()
    }


    fun reset() {
        userOrderPaidConfirmation.value = null
        orderDeliveredConfirmation.value = null
    }

    fun refreshOrder() {
        Timber.e("TestingUpdate")
        orderModel?.id?.let { initializwOrderLivedata.value = it}
    }

    fun sendUpdateLocation(latLng: LatLng?, id: String? = null) {

        latLng ?: return

        orderProcess.sendUpdateLocation(
                SendDriverLocationModel().apply {
                    if(id != null) orderId = id
                    location = Location().apply {
                        latitude = latLng.latitude
                        longitude = latLng.longitude
                    }
                })
    }

    fun invokeShowUserConfirmed(order: OrderModel) {

        ShowUserConfirmedModelLD.value = ShowUserConfirmedModel().apply {

            buyerId = order.buyerId
            orderId = order.id
        }

    }

    fun resubmitCancelOrder() {
        cancelOrderReqLivedata.value?.let {
            cancelOrderReqLivedata.value = it
        }
    }

    fun resubmitUserConfirmation() {
        ShowUserConfirmedModelLD.value?.let {
            ShowUserConfirmedModelLD.value = it
        }
    }

    fun clearMessageChat() {
        messagesChatMap.clear()
        messageBadgesCount.value = null
    }

    fun onRecieveMessage(messageJson: JsonObject?) {

        messageJson ?: return

        val message = Parser.getChatMessageFromJson(messageJson)

        message?.orderId?.let { orderId ->

            val list = messagesChatMap[orderId] ?: ArrayList()

            //if messageFound
            list.forEach {
                if (it.messageDate == message.messageDate) {
                    messageBadgesCount.value = MessageChatBadge(orderId, list.size.toString())
                    return
                }
            }

            list.add(message)
            messagesChatMap[orderId] = list
            messageBadgesCount.value = MessageChatBadge(orderId, list.size.toString())

        }
    }


}