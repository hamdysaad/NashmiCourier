package com.mnasat.nashmi.courier.revamp.order.order_process

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.model.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.socket.MessageResponse

import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.MessageChatBadge
import com.mnasat.nashmi.courier.utilis.DISALLOWED_OPERATION
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response
import timber.log.Timber


class OrderProcessViewModel(val orderRepo : OrderRepo , val orderProcess : OrderProcess) : ViewModel() {


    val messagesChatMap = HashMap<String , ArrayList<MessageResponse>>()

    val messageBadgesCount = MutableLiveData<MessageChatBadge>()


    val signalRService = orderProcess.signalRService

    var orderModel: OrderModel? = null

    val invoiceIssued = signalRService.invoiceIssued


    val orderRefreshLivedata = orderProcess.orderRefreshLivedata

    //Start Cancel Order livedata
    val cancelOrderReqLivedata = MutableLiveData<CancelOrderModel>()

    val cancelOrderBySocket = Transformations.switchMap(cancelOrderReqLivedata){
        orderRepo.cancelOrderBySocket(it)
    }
    //End Cancel Order livedata


    // Start invoke ShowU ser Confirmed
    val ShowUserConfirmedModelLD = MutableLiveData<ShowUserConfirmedModel>()

    val showUserConfirmedModelRes = Transformations.switchMap(ShowUserConfirmedModelLD){
        orderRepo.showUserConfirmedMode(it)
    }
    //Start invoke ShowU ser Confirmed

    val orderProcessLivedata = MutableLiveData<OrderModel>()

    val orderStateChanged = Transformations.switchMap(orderProcessLivedata){
        orderProcess.changeOrderState(it)
    }

    /*Initialize Order*/
    private val initializwOrderLivedata = MutableLiveData<String>()

    private val orderDetailsRes = Transformations.switchMap(initializwOrderLivedata){
        orderRepo.callGerOrderDetails(it)
    }

    val initializeOrderRes = Transformations.map(orderDetailsRes){
        Timber.e("status ${it.status}")
        orderModel = it.data
        clearMessageChat()
        orderProcess.initializeOrderProcess(it)
    }

    val userOrderPaidConfirmation = orderProcess.orderPaidConfirmation
    val orderDeliveredConfirmation = orderProcess.orderDeliveredConfirmation


    val TAG = OrderProcessViewModel::class.java.simpleName

    var isOrderCanceled = signalRService.orderedCanceled
    var isStoreCanceled = signalRService.storeOrderCanceled
    var closeOrderBySystem = signalRService.closeOrderBySystem


    var MLDOrderStatusResponse = MutableLiveData<GetOrderStatusResponse>()
    var getOrderStatusResponse: GetOrderStatusResponse? = null
    var orderProcessRepo = OrderProcessRepo()
    val orderStatusResponse = MutableLiveData<JsonObject>()
    val ordersHitMapResponse = MutableLiveData<JsonObject>()
    val invoiceIssuedResponse = MutableLiveData<JsonObject>()
    val invoiceIssuedUpdatedResponse = MutableLiveData<JsonObject>()

    val receiveMessageResponse = signalRService.receiveMessage

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem
    val userOrderDeliveredConfirmation = MutableLiveData<Boolean>()
    val userOrderPaymentTypeUpdated = MutableLiveData<JsonObject>()





    private var myJob: Job? = null
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    var rateStatusCode = MutableLiveData<Int>()
    val socketErrorType = MutableLiveData<Int>()
    val issueInvoicePriceLiveData = MutableLiveData<String>()


    @SuppressLint("StaticFieldLeak")
    var step = MutableLiveData<Int>()
    var counter = 1

    fun sendMessage(event: String, updateOrderStatusModel: UpdateOrderStatusModel) {
        signalRService.sendMessage(event, updateOrderStatusModel)
        Log.d("OrderProcessViewModel", "" + event)
    }

    fun listenOrderStatus() {
       /*signalRService.orderStatusUpdated!!
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    orderStatusResponse.postValue(it)

                })*/


    }

    fun listenOrdersHitMap() {
       signalRService.orderHitMap!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    orderStatusResponse.postValue(it)

                })

    }


    fun listenReceiveMessage() {

       /*signalRService.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    receiveMessageResponse.postValue(it.get("orderId").asString)

                })*/

    }

    fun listenUserOrderDeliveredConfirmation() {

    /*   signalRService.userOrderDeliveredConfirmation!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    if (FastSave.getInstance().getString(ORDER_ID, "").equals(it.get("orderId").asString))
                        userOrderDeliveredConfirmation.postValue(true)
                })*/

    }

    fun listenUserOrderPaymentTypeUpdated() {

//       signalRService.userOrderPaymentTypeUpdated!!.subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe({
//
//                    userOrderPaymentTypeUpdated.postValue(it)
//
//                })

    }


    fun listenUserOrderPaidConfirmation() {

       /*signalRService.userOrderPaidConfirmation!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    if (FastSave.getInstance().getString(ORDER_ID, "").equals(it.get("orderId").asString))
                        userOrderPaidConfirmation.postValue(true)

                })*/

    }

    fun listenInvoiceIssued() {
        /*SignalRService.getInstance()?.invoiceIssued!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    invoiceIssuedResponse.postValue(it)

                })*/

    }

    fun listenInvoiceIssuedUpdated() {
       signalRService.invoiceIssuedUpdated!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    invoiceIssuedUpdatedResponse.postValue(it)

                })

    }

    fun getOrderStatus() {
        getOrderStatusResponse = orderProcessRepo.getOrderStatus()
        if (getOrderStatusResponse != null) {
            MLDOrderStatusResponse.postValue(getOrderStatusResponse)
        }
    }


    fun listenOrderReassignedBySupport() {
       /*signalRService.orderReassignedBySupport!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    closeOrderBySystemResponse.postValue(true)

                })*/

    }


    fun updateDriverLocation(event: String, driverLocation: SendDriverLocationModel) {
        signalRService.sendMessage(event, driverLocation)
    }

    fun issueInvoicePrice(price: String) {
        issueInvoicePriceLiveData.postValue(price)
    }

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


    fun subscribeSocketError() {
        signalRService.subscribe<JsonObject>(SOCKET_ERROR, Action1 {
            val errorType = it.get("errorType").asInt
            val message = it.get("message").asString
            Log.e(TAG, "errorType=$errorType")
            Log.e(TAG, "message=$message")
            if (errorType == DISALLOWED_OPERATION) {
                socketErrorType.postValue(errorType)
            }
        })
    }


    fun listenSocketMethods() {
        listenReceiveMessage()
        listenOrderStatus()
        listenOrdersHitMap()
        listenOrderReassignedBySupport()
        listenUserOrderDeliveredConfirmation()
        listenUserOrderPaymentTypeUpdated()
        listenUserOrderPaidConfirmation()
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
        initializwOrderLivedata.value = orderId
    }

    fun resubmitChangeOrderStatus() {
        orderProcessLivedata.value?.let {
            orderProcessLivedata.value = it

        }
    }

    fun finishOrder() {
        orderProcess.finishOrder()
    }


    fun reset(){
        userOrderPaidConfirmation.value = null
        orderDeliveredConfirmation.value = null
    }

    fun refreshOrder() {
        orderModel?.id?.let { initializeOrder(it) }
    }

    fun sendUpdateLocation(latLng: LatLng) {
        orderProcess.sendUpdateLocation(
                SendDriverLocationModel().apply {
                    location = Location().apply {
                        latitude = latLng.latitude
                        longitude = latLng.longitude
                    }
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                })
    }

    fun invokeShowUserConfirmed(order: OrderModel) {

        ShowUserConfirmedModelLD.value =  ShowUserConfirmedModel().apply {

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
            ShowUserConfirmedModelLD.value  = it
        }
    }

    fun clearMessageChat() {
        messagesChatMap.clear()
        messageBadgesCount.value = null
    }

    fun onRecieveMessage(messageJson: JsonObject?) {

        messageJson ?: return

        val message = Parser.getChatMessageFromJson(messageJson)

        message.orderId?.let { orderId ->

            val list =  messagesChatMap[orderId] ?: ArrayList()

            //if messageFound
            list.forEach {
                if(it.messageDate == message.messageDate)   {
                    messageBadgesCount.value = MessageChatBadge(orderId , list.size.toString())
                    return
                }
            }

            list.add(message)
            messagesChatMap[orderId] = list
            messageBadgesCount.value = MessageChatBadge(orderId , list.size.toString())

        }
    }

}