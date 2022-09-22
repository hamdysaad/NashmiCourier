package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.domain.models.SocketErrorModel
import base.shgardi.basestructure.domain.usecaes.chat.GetUnreadMessagesUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import com.google.gson.Gson
import com.mnasat.nashmi.courier.clean.data.mapper.OrderPaymentInfoMapper
import com.mnasat.nashmi.courier.clean.data.mapper.OrderUserInfoMapper
import com.mnasat.nashmi.courier.clean.domain.entities.*
import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler.Companion.ORDER_ID_TAG
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NewOrderProcessViewModel @Inject constructor(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val showUserConfirmedModeUseCase: ShowUserConfirmedModeUseCase,
    private val socket: CourierSocket,
    private val socketErrorListenerUseCase: SocketErrorListenerUseCase,
    private val getUnreadMessagesUseCase: GetUnreadMessagesUseCase,
    private val askUserToPayOrderUseCase: AskUserToPayOrderUseCase,
    private val setOrderIsReadyUseCase: SetOrderIsReadyUseCase
) : ViewModel() {


    private var job: Job? = null
    private val updateOrderStatusTimerJob = CoroutineScope(Dispatchers.IO)
    private val cancelOrderTimerJob = CoroutineScope(Dispatchers.IO)

    private var _showConfirmOrderWasReadyDialogMutableStateFLow = MutableStateFlow<Boolean?>(null)
    val showConfirmOrderWasReadyDialogStateFlow: StateFlow<Boolean?> =
        _showConfirmOrderWasReadyDialogMutableStateFLow

    private val storePickupConfirmationListener =
        socket.storePickupConfirmation.asLiveData()
    private val orderStatusUpdateListener = socket.orderStatusUpdated.asLiveData()
    private val storeNotConfirmedPickupListener =
        socket.StoreNotConfirmedPickup.asLiveData()
    private val orderDropOffUpdated = socket.orderDropOffUpdated.asLiveData()
    private val isDriverChanged = socket.driverChanged.conflate().asLiveData()
    private val isOrderCanceled = socket.orderedCanceled.asLiveData()
    private val isStoreCanceled = socket.storeOrderCanceled.asLiveData()
    private val closeOrderBySystem = socket.closeOrderBySystem.asLiveData()
    private val isPaidConfirmation = socket.userOrderPaidConfirmation.asLiveData()
    val orderReassignedBySupport = socket.orderReassignedBySupport.asLiveData()
    private val paymentMethodUpdated =
        socket.userOrderPaymentTypeUpdated.asLiveData()
    private val userOrderDelivered =
        socket.userOrderDeliveredConfirmation.asLiveData()
    private val socketErrorHandler = socket.socketErrorHandler.asLiveData()

    val orderModelLD = MutableLiveData<OrderModel?>()
    val cancelOrderReasonLiveData = MutableLiveData<Resource<MutableList<OrderCancelReason>?>>()

    private val _unreadMessagesCount = MutableLiveData(0)
    val unreadMessagesCount: LiveData<Int> = _unreadMessagesCount

    val refreshUnreadMessagesCountReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION) {
                orderModelLD.value?.id?.let {
                    if (it == intent.getStringExtra(ORDER_ID_TAG))
                        increaseUnreadMessagesCount()
                }
            }
        }
    }

    val channel = MutableStateFlow<OrderProcessEvent>(OrderProcessEvent.HandleLoading(true))

    private val userPaidConfirmationObserver = Observer<String?> {
        it ?: return@Observer

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id)

    }

    fun isSameOrder(id: String?) = id == orderModelLD.value?.id

    private val storePickupConfirmationObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storePickupConfirmationListener")

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id) { order ->
            orderModelLD.value = order?.apply {
                shouldStoreConfirm = false
            }
        }

    }

    private val orderStatusUpdateObserver = Observer<OrderModel?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderStatusUpdated")

        if (!isSameOrder(it.id)) return@Observer

        job?.cancel()

        handleLoading(false)

        // show _showConfirmOrderWasReadyDialog when status updated to delivering and order type is food
        if (it.needInvoice().not() && it.orderStatus == OrderStatus.DELIVERING) {
            _showConfirmOrderWasReadyDialogMutableStateFLow.value = true
        }

        if (it.orderUpdateBySupport == true)
            it.orderUpdateBySupport = false

        if (it.isOrderCompleted()) {
            channel.value = OrderProcessEvent.OrderFinished

            return@Observer
        }
//        viewModelScope.launch {
//        courierSignalRService.orderStatusUpdated.emit(it)
//        }

        handleOrderStatusUpdateSuccess()

    }

    private val storeNotConfirmedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storeNotConfirmedPickupListener")

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id) { order ->
            orderModelLD.value = order?.apply {
                shouldStoreConfirm = true
            }
        }

        channel.value = OrderProcessEvent.StoreNotConfirmedPickup

    }

    private val orderDropOffChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderDropOffUpdated")

        if (!isSameOrder(it)) return@Observer

        getOrderDetails(orderModelLD.value?.id)


    }

    private val driverChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isDriverChanged")

        if (!isSameOrder(it)) return@Observer

        channel.value = OrderProcessEvent.OrderCanceled


    }

    private val orderReAssignedBySupportObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("OrderReAssigned fired Observer")

        if (!isSameOrder(it)) return@Observer

        channel.value = OrderProcessEvent.OrderReAssignedBySupport

    }

    private val orderCanceledObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isStoreCanceled")
        if (isSameOrder(it)) {
            cancelOrderTimerJob.cancel()
            handleLoading(false)
            channel.value = OrderProcessEvent.OrderCanceled
        }

    }

    private val socketErrorObserver = Observer<SocketErrorModel?> {
        it ?: return@Observer
        cancelOrderTimerJob.cancel()
        handleLoading(false)
        channel.value = OrderProcessEvent.SocketError(it.getMessage())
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
        orderReassignedBySupport.observeForever(orderReAssignedBySupportObserver)
        isOrderCanceled.observeForever(orderCanceledObserver)
        isStoreCanceled.observeForever(orderCanceledObserver)
        closeOrderBySystem.observeForever(orderCanceledObserver)
//        socketErrorHandler.observeForever(socketErrorObserver)
        socketErrorListenerUseCase.subscribe {
            socket.socketErrorHandler.tryEmit(it)
        }
    }

    fun invokePartnerUserConfirmed(order: OrderModel) {

        job = updateOrderStatusTimerJob.launch {
            delay(7000)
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


    fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)? = null) {
        if (orderId.isNullOrEmpty()) {
            viewModelScope.launch {
                orderModelLD.value = null
            }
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

            viewModelScope.launch {
                orderModelLD.value = order
                callback?.invoke(order)
            }

            updateUnreadMessagesCount()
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

    fun cancelOrderBySocket(extra: String?, reason: OrderCancelReason, orderid: String) {
        handleLoading(true)
        cancelOrderUseCase(CancelOrderModel().apply
        {
            if (!extra.isNullOrEmpty()) cancellationReasonDesc = extra
            cancellationReasonId = "" + reason.id
            orderId = orderid

        }) {
            handleLoading(false)
            channel.value = OrderProcessEvent.OrderCanceled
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
        orderReassignedBySupport.removeObserver(orderReAssignedBySupportObserver)
        isOrderCanceled.removeObserver(orderCanceledObserver)
        isStoreCanceled.removeObserver(orderCanceledObserver)
        closeOrderBySystem.removeObserver(orderCanceledObserver)
        super.onCleared()
    }

    sealed class OrderProcessEvent {
        object OrderFinished : OrderProcessEvent()
        object StoreNotConfirmedPickup : OrderProcessEvent()
        object OrderCanceled : OrderProcessEvent()
        object OrderReAssignedBySupport : OrderProcessEvent()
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
            status = orderModelLD.value?.getNextOrderStep(orderModelLD.value?.orderStatus ?: 0)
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

    fun getChatOtherSideInfo(storeName: String?): ChatOtherSideInfo {
        val order = orderModelLD.value
        return ChatOtherSideInfo(
            name =
            (if (order?.orderType == OrderType.FOOD.type) order.buyerInfo?.fullName + " & " + storeName
            else order?.buyerInfo?.fullName).toString(), order?.buyerInfo?.phoneNumber ?: "",
            OtherSideLocation(
                order?.dropOffLocation?.latitude ?: 0.0,
                order?.dropOffLocation?.longitude
            )
        )
    }

    private fun updateUnreadMessagesCount() {
        orderModelLD.value?.id?.let { orderId ->
            getUnreadMessagesUseCase.getListOfOrdersUnreadMessagesCount(listOf(orderId)) { list ->
                if (list.isNotEmpty())
                    _unreadMessagesCount.postValue(list[0].unReadedMessageCount)
            }
        }
    }

    fun clearUnreadMessagesCount() {
        viewModelScope.launch {
            _unreadMessagesCount.value = 0
        }
    }

    fun increaseUnreadMessagesCount() {
        viewModelScope.launch {
            _unreadMessagesCount.value = (_unreadMessagesCount.value ?: 0) + 1
        }
    }

    fun askUserToPay(orderModel: OrderModel?) {
        orderModel ?: return
        viewModelScope.launch(Dispatchers.IO) {
            orderModel.id?.let { askUserToPayOrderUseCase.invoke(it) }
        }
    }

    fun setOrderIsReady(orderIsReady: Boolean?, orderId: String?) {
        viewModelScope.launch {
            setOrderIsReadyUseCase.invoke(SetOrderIsReady(orderIsReady, orderId)).collectLatest {
                Timber.d("setOrderIsReadyUseCase: $it")
            }
        }
    }
}