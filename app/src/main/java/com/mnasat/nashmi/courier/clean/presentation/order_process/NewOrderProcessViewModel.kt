package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.util.Log
import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.clean.data.mapper.OrderPaymentInfoMapper
import com.mnasat.nashmi.courier.clean.data.mapper.OrderUserInfoMapper
import com.mnasat.nashmi.courier.clean.domain.entities.*
import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import timber.log.Timber

class NewOrderProcessViewModel(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val showUserConfirmedModeUseCase: ShowUserConfirmedModeUseCase,
    private val signalRService: SignalRService
) : ViewModel() {


    private var job: Job? = null
    private val updateOrderStatusTimerJob = CoroutineScope(Dispatchers.IO)
    private val cancelOrderTimerJob = CoroutineScope(Dispatchers.IO)


    private val storePickupConfirmationListener =
        signalRService.storePickupConfirmation.distinctUntilChanged()
    private val orderStatusUpdateListener = signalRService.orderStatusUpdated.distinctUntilChanged()
    private val storeNotConfirmedPickupListener =
        signalRService.StoreNotConfirmedPickup.distinctUntilChanged()
    private val orderDropOffUpdated = signalRService.orderDropOffUpdated.distinctUntilChanged()
    private val isDriverChanged = signalRService.driverChanged.distinctUntilChanged()
    private val isOrderCanceled = signalRService.orderedCanceled.distinctUntilChanged()
    private val isStoreCanceled = signalRService.storeOrderCanceled.distinctUntilChanged()
    private val closeOrderBySystem = signalRService.closeOrderBySystem.distinctUntilChanged()
    private val isPaidConfirmation = signalRService.userOrderPaidConfirmation.distinctUntilChanged()
    private val paymentMethodUpdated =
        signalRService.userOrderPaymentTypeUpdated.distinctUntilChanged()
    private val userOrderDelivered =
        signalRService.userOrderDeliveredConfirmation.distinctUntilChanged()

    private val socketErrorHandler = signalRService.socketErrorHandler.distinctUntilChanged()

    val orderModelLD = MutableLiveData<OrderModel?>()
    val cancelOrderReasonLiveData = MutableLiveData<Resource<MutableList<OrderCancelReason>?>>()

    val channel = MutableStateFlow<OrderProcessEvent>(OrderProcessEvent.HandleLoading(true))

    private val userPaidConfirmationObserver = Observer<JsonObject?> {
        it ?: return@Observer

        if (!isSameOrder(it.getAsJsonPrimitive("orderId")?.asString?.toString())) return@Observer

        getOrderDetails(orderModelLD.value?.id)

        signalRService.userOrderPaidConfirmation.value = null
        signalRService.userOrderDeliveredConfirmation.value = null
        signalRService.userOrderPaymentTypeUpdated.value = null

    }

    fun isSameOrder(id: String?) = id == orderModelLD.value?.id

    private val storePickupConfirmationObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storePickupConfirmationListener")

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id)

        signalRService.storePickupConfirmation.value = null
    }

    private val orderStatusUpdateObserver = Observer<Resource<OrderModel?>> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderStatusUpdated")

        if (!isSameOrder(it.data?.id)) return@Observer

        job?.cancel()

        handleLoading(false)

        if (it.data?.orderUpdateBySupport == true)
            it.data?.orderUpdateBySupport = false

        if (it.data?.isOrderCompleted() == true) {
            channel.value = OrderProcessEvent.OrderFinished
            signalRService.orderStatusUpdated.value = null
            return@Observer
        }

        handleOrderStatusUpdateSuccess()
        signalRService.orderStatusUpdated.value = null

    }

    private val storeNotConfirmedObserver = Observer<JsonObject?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storeNotConfirmedPickupListener")

        if (!isSameOrder(it["orderId"].asString)) return@Observer

        //getOrderDetails(orderModelLD.value?.id)

        //todo set shouldStoreConfirm to false
        orderModelLD.value = orderModelLD.value?.apply {
            shouldStoreConfirm = true
        }

        channel.value = OrderProcessEvent.StoreNotConfirmedPickup

        signalRService.StoreNotConfirmedPickup.value = null
    }

    private val orderDropOffChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderDropOffUpdated")

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id)

        signalRService.orderDropOffUpdated.value = null
    }


    private val driverChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isDriverChanged")

        if (!isSameOrder(it)) return@Observer

        channel.value = OrderProcessEvent.OrderCanceled

        signalRService.driverChanged.value = null
    }

    private val orderCanceledObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isStoreCanceled")
        if (isSameOrder(it)) {
            cancelOrderTimerJob.cancel()
            handleLoading(false)
            channel.value = OrderProcessEvent.OrderCanceled
        }
        signalRService.orderedCanceled.value = null
        signalRService.closeOrderBySystem.value = null
        signalRService.storeOrderCanceled.value = null
    }

    private val socketErrorObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired socketErrorObserver $it")
        if (isSameOrder(it)) {
            cancelOrderTimerJob.cancel()
            handleLoading(false)
            channel.value = OrderProcessEvent.SocketError(it)
        }
        signalRService.socketErrorHandler.value = null
    }

    init {

        storePickupConfirmationListener.observeForever(storePickupConfirmationObserver)
        isPaidConfirmation.observeForever(userPaidConfirmationObserver)
        paymentMethodUpdated.observeForever(userPaidConfirmationObserver)
        userOrderDelivered.observeForever(userPaidConfirmationObserver)
        orderStatusUpdateListener.observeForever(orderStatusUpdateObserver)
        storeNotConfirmedPickupListener.observeForever(storeNotConfirmedObserver)
        orderDropOffUpdated.observeForever(orderDropOffChangedObserver)
        isDriverChanged.observeForever(driverChangedObserver)
        isOrderCanceled.observeForever(orderCanceledObserver)
        isStoreCanceled.observeForever(orderCanceledObserver)
        closeOrderBySystem.observeForever(orderCanceledObserver)
        socketErrorHandler.observeForever(socketErrorObserver)
    }

    fun invokePartnerUserConfirmed(order: OrderModel) {

        job =  updateOrderStatusTimerJob.launch {
            delay(10000)
            handleLoading(false)
        }

        showPartnerConfirmedModeUseCase(ShowPartnerConfirmedModel().apply {
            orderNumber = order.orderNumber
            storeId = order.store?.id
            orderId = order.id
        }) {

            when (it.status) {
                Status.LOADING -> handleLoading(true)
                else -> {
                    job?.cancel()
                    handleLoading(false)
                }
            }
        }
    }


    fun getOrderDetails(orderId: String?) {
        if (orderId.isNullOrEmpty()) {
            orderModelLD.value = null
            return
        }
        handleLoading(true)
        getOrderDetailsUseCase.invoke(orderId = orderId) {
            handleLoading(false)

            val order = mapOrderType(it)

            if (order?.updateOrderStatusIfInvoiceIssued() == true) {
                invokeOrderUpdateStatus()
                return@invoke
            }
            orderModelLD.value = order

        }
    }

    fun getOrderCancellationReasons(orderType: Int, orderStatues: Int) {
        handleLoading(true)
        getOrderDetailsUseCase.getCancellationReasons(orderType, orderStatues) {
            handleLoading(false)
            if (it.status == Status.SUCCESS)
                cancelOrderReasonLiveData.postValue(Resource(Status.SUCCESS, data = it.data))
            else if (it.status == Status.ERROR)
                cancelOrderReasonLiveData.postValue(Resource.error(it.message))
        }
    }

    private fun handleLoading(isLoading: Boolean) {
        channel.value = OrderProcessEvent.HandleLoading(isLoading)
    }

    fun mapOrderType(order: OrderModel?): OrderModel? {
        val gson = Gson()

        return when (order?.orderType) {
            OrderType.NORMAL.type -> gson.fromJson(gson.toJson(order), NormalOrderModel::class.java)
            OrderType.FOOD.type -> gson.fromJson(gson.toJson(order), FoodOrderModel::class.java)
            OrderType.GROCERY.type -> gson.fromJson(
                gson.toJson(order),
                GroceryOrderModel::class.java
            )
            OrderType.PHARMACY.type -> gson.fromJson(
                gson.toJson(order),
                PharmacyOrderModel::class.java
            )
            OrderType.PACKAGE.type -> gson.fromJson(
                gson.toJson(order),
                PackageOrderModel::class.java
            )
            OrderType.SEARCH.type -> gson.fromJson(gson.toJson(order), SearchOrderModel::class.java)
            OrderType.SERVE.type -> gson.fromJson(gson.toJson(order), ServeOrderModel::class.java)
            OrderType.MERCHANT.type -> gson.fromJson(
                gson.toJson(order),
                MerchantOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION.type -> gson.fromJson(
                gson.toJson(order),
                SystemIntegrationCashOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_CASH.type -> gson.fromJson(
                gson.toJson(order),
                SystemIntegrationCashOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type -> gson.fromJson(
                gson.toJson(order),
                SystemIntegrationCashSilentOrderModel::class.java
            )
            OrderType.INTEGRATION.type -> gson.fromJson(
                gson.toJson(order),
                IntegrationOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_SILENT.type -> gson.fromJson(
                gson.toJson(order),
                SystemIntegrationSilentOrderModel::class.java
            )
            else -> order
        }
    }

    fun cancelOrderBySocket(extra: String?, reason: OrderCancelReason, orderid: String) =
        cancelOrderUseCase(CancelOrderModel().apply {
            if (!extra.isNullOrEmpty()) cancellationReasonDesc = extra
            cancellationReasonId = "" + reason.id
            orderId = orderid

        }) {
            handleLoading(true)
            when (it.status) {
                Status.LOADING -> handleLoading(true)
                else -> {
                    cancelOrderTimerJob.launch {
                        delay(3000)
                        handleLoading(false)
                        channel.value = OrderProcessEvent.OrderCanceled
                    }
                }
            }
        }

    override fun onCleared() {
        orderStatusUpdateListener.removeObserver(orderStatusUpdateObserver)
        storePickupConfirmationListener.removeObserver(storePickupConfirmationObserver)
        isPaidConfirmation.removeObserver(userPaidConfirmationObserver)
        paymentMethodUpdated.removeObserver(userPaidConfirmationObserver)
        userOrderDelivered.removeObserver(userPaidConfirmationObserver)
        storeNotConfirmedPickupListener.removeObserver(storeNotConfirmedObserver)
        orderDropOffUpdated.removeObserver(orderDropOffChangedObserver)
        isDriverChanged.removeObserver(driverChangedObserver)
        isOrderCanceled.removeObserver(orderCanceledObserver)
        isStoreCanceled.removeObserver(orderCanceledObserver)
        closeOrderBySystem.removeObserver(orderCanceledObserver)
        super.onCleared()
    }

    sealed class OrderProcessEvent {
        object OrderFinished : OrderProcessEvent()
        object StoreNotConfirmedPickup : OrderProcessEvent()
        object OrderCanceled : OrderProcessEvent()
        class SocketError(val message: String) : OrderProcessEvent()
        class HandleLoading(val isLoading: Boolean) : OrderProcessEvent()
    }


    private fun getNextOrderStep(): Int? {
        if ((orderModelLD.value?.orderStatus
                ?: 0) in OrderStatus.ASSIGNING_DRIVER..OrderStatus.DELIVERING
        ) {
            return (orderModelLD.value?.orderStatus ?: 0) + 1
        }
        return null
    }

    fun invokeOrderUpdateStatus() {

        job = updateOrderStatusTimerJob.launch {
            delay(10000)
            handleLoading(false)
            handleOrderStatusUpdateSuccess()
        }

        updateOrderStatusUseCase(UpdateOrderStatusModel().apply {
            orderId = orderModelLD.value?.id
            status = getNextOrderStep()
        }) {
            when (it.status) {
                Status.LOADING -> handleLoading(true)
                else -> {
                    job?.cancel()
                    handleLoading(false)
                    handleOrderStatusUpdateSuccess()
                }
            }
        }

    }
    private fun handleOrderStatusUpdateSuccess() {

        if (getNextOrderStep() == OrderStatus.DELIVERED) {
            channel.value = OrderProcessEvent.OrderFinished
            return
        }
        getOrderDetails(orderModelLD.value?.id)
    }

    fun getOrderPaymentInfo() =
        OrderPaymentInfoMapper.transform(orderModelLD.value)

    fun getOrderUserInfo() = OrderUserInfoMapper.transform(orderModelLD.value)

    fun showUserConfirmedMode() =
        showUserConfirmedModeUseCase(ShowUserConfirmedModel().apply {
            buyerId = orderModelLD.value?.buyerId
            orderId = orderModelLD.value?.id
        }) {
            when (it.status) {
                Status.LOADING -> handleLoading(true)
                else -> {
                    handleLoading(false)
                    getOrderDetails(orderModelLD.value?.id)
                }
            }
        }

    fun getChatOtherSideInfo(): ChatOtherSideInfo {
        val order = orderModelLD.value
        return ChatOtherSideInfo(
            order?.buyerInfo?.fullName ?: "", order?.buyerInfo?.phoneNumber ?: "",
            OtherSideLocation(
                order?.dropOffLocation?.latitude ?: 0.0,
                order?.dropOffLocation?.longitude
            )
        )
    }

}