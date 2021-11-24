package com.mnasat.nashmi.courier.presentation.orders.orderprocess

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import timber.log.Timber


class OrderProcessViewModel(val orderRepo: OrderRepo, val orderProcess: OrderProcess) :
    ViewModel() {


    val signalRService = orderProcess.signalRService

    val orderStatusUpdateListener = signalRService.orderStatusUpdated

    val storePickupConfirmationListener = signalRService.storePickupConfirmation

    val storeNotConfirmedPickupListener = signalRService.StoreNotConfirmedPickup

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

        if (it.status == Status.EMPTY) {
            return@map orderProcess.initializeOrderProcess(Resource.Companion.error<OrderModel>(null))
        }

        orderModel = it.data
        it.data?.items?.forEach { orderItemModel: OrderItemModel ->
            orderItemModel.itemDetailsModel =
                Parser.parseItemDetails(orderItemModel.itemDetail ?: "")
        }

        orderProcess.initializeOrderProcess(it)
    }

    val userOrderPaidConfirmation = orderProcess.orderPaidConfirmation
    val orderDeliveredConfirmation = orderProcess.orderDeliveredConfirmation


    val TAG = OrderProcessViewModel::class.java.simpleName

    var isOrderCanceled= signalRService.orderedCanceled.asLiveData()
    var isDriverChanged = signalRService.driverChanged.asLiveData()
    var isStoreCanceled = signalRService.storeOrderCanceled.asLiveData()
    var closeOrderBySystem = signalRService.closeOrderBySystem.asLiveData()


//    val receiveMessageResponse = signalRService.receiveMessage

//    val closeOrderBySystemResponse = signalRService.closeOrderBySystem


    private var myJob: Job? = null
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    var rateStatusCode = MutableLiveData<Int>()


    fun sendCancelReason(request: CancelOrderModel) {
        cancelOrderReqLivedata.value = request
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

        if (initializwOrderLivedata.value != orderId) {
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


    /*fun reset() {
        userOrderPaidConfirmation.value = null
        orderDeliveredConfirmation.value = null
    }*/

    fun refreshOrder() {
        Timber.e("TestingUpdate")
        orderModel?.id?.let { initializwOrderLivedata.value = it }
    }

    fun invokeShowUserConfirmed(order: OrderModel) {

        ShowUserConfirmedModelLD.value = ShowUserConfirmedModel().apply {

            buyerId = order.buyerId
            orderId = order.id
        }

    }

    fun invokePartnerUserConfirmed(order: OrderModel) {
        orderRepo.showPartnerConfirmedMode(ShowPartnerConfirmedModel().apply {
            orderNumber = order.orderNumber
            storeId = order.store?.id
            orderId = order.id
        })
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


}