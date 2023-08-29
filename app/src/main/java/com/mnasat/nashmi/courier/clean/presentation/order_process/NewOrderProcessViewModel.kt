package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.shgardi.generalconfig.GeneralConfigSingle
import com.google.gson.Gson
import com.mnasat.nashmi.courier.clean.data.mapper.OrderPaymentInfoMapper
import com.mnasat.nashmi.courier.clean.data.mapper.OrderUserInfoMapper
import com.mnasat.nashmi.courier.clean.domain.entities.*
import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.CreateOrderCourierWaitingTimeRequestBody
import com.mnasat.nashmi.courier.domain.order_paid.OrderPaid
import com.mnasat.nashmi.courier.domain.order_paid.OrderPaidListener
import com.mnasat.nashmi.courier.domain.order_payment_type_update.OnOrderPaymentTypeUpdatedListener
import com.mnasat.nashmi.courier.domain.order_payment_type_update.OrderPaymentTypeUpdated
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.domain.usecases.orders.running_order_details.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.*
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationSubscription
import com.mnasat.nashmi.courier.push_notification.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.push_notification.MyCustomNotificationHandler.Companion.ORDER_ID_TAG
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.shgardi.basecore.pref.User
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.socket.SocketMethodObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flow
import shgardi.order.chat.group.domain.GetUnreadMessagesUseCase
import shgardi.order.chat.group.presentation.ChatInfo
import shgardi.order.chat.group.presentation.OtherSideLocation
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NewOrderProcessViewModel @Inject constructor(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val showUserConfirmedModeUseCase: ShowUserConfirmedModeUseCase,
    private val getUnreadMessagesUseCase: GetUnreadMessagesUseCase,
    private val askUserToPayOrderUseCase: AskUserToPayOrderUseCase,
    private val orderCancellationSubscription: OrderCancellationSubscription,
    private val storePickupConfirmationUseCase: StorePickupConfirmationSocketListener,
    private val orderStatusUpdatedSocketListener: OrderStatusUpdatedSocketListener,
    private val storePickNoSocketListener: StorePickupNotConfirmationSocketListener,
    private val orderDropOffUpdatedSocketListener: OrderDropOffUpdatedSocketListener,
    private val orderPaidSocketListener: OrderPaidSocketListener,
    private val approveDriverReassignListener: ApproveDriverReassignListener,
    private val orderPaymentTypeUpdatedSocketListener: OrderPaymentTypeUpdatedSocketListener,
    private val orderDeliveredConfirmationSocketListener: OrderDeliveredConfirmationSocketListener,
    private val createOrderCourierWaitingTimeUseCase: CreateOrderCourierWaitingTimeUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val orderPaid: OrderPaid,
    private val orderPaymentTypeUpdated: OrderPaymentTypeUpdated,
    private val getUserProfileUseCase: com.shgardi.auth.domain.profile.GetUserProfileUseCase
) : ViewModel(), OrderPaidListener, OnOrderPaymentTypeUpdatedListener {


    private var cancelOrderJop: Job? = null
    private var job: Job? = null
    private val updateOrderStatusTimerJob = CoroutineScope(Dispatchers.IO)
    private val cancelOrderTimerJob = CoroutineScope(Dispatchers.IO)


    val orderModelLD = MutableLiveData<OrderModel?>()
    val cancelOrderReasonLiveData =
        MutableLiveData<NetworkResource<MutableList<OrderCancelReason>?>>()

    private val _unreadMessagesCount = MutableLiveData(0)
    val unreadMessagesCount: LiveData<Int> = _unreadMessagesCount

    val refreshUnreadMessagesCountReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION) {
                orderModelLD.value?.id?.let {
                    if (it == intent.getStringExtra(ORDER_ID_TAG)) increaseUnreadMessagesCount()
                }
            }
        }
    }

    val channel = MutableStateFlow<OrderProcessEvent>(OrderProcessEvent.HandleLoading(true))

    private val updateOrderStatusObserver = SocketMethodObserver<String?> { orderId ->
        orderId ?: return@SocketMethodObserver
        if (!isSameOrder(orderId)) return@SocketMethodObserver
        getOrderDetails(orderModelLD.value?.id)
    }

    private fun isSameOrder(id: String?) = id == orderModelLD.value?.id

    private val storePickupConfirmationObserver = SocketMethodObserver<String?> {
        it ?: return@SocketMethodObserver
        Timber.e("NewOrderProcessViewModel fired storePickupConfirmationListener")

        if (!isSameOrder(it)) return@SocketMethodObserver

        getOrderDetails(orderModelLD.value?.id) { order ->
            orderModelLD.value = order?.apply {
                shouldStoreConfirm = false
            }
        }

    }

    private val orderStatusUpdateObserver = SocketMethodObserver<OrderModel?> {
        it ?: return@SocketMethodObserver
        Timber.e("NewOrderProcessViewModel fired orderStatusUpdated")
        if (!isSameOrder(it.id)) return@SocketMethodObserver
        job?.cancel()
        handleLoading(false)
        if (it.orderUpdateBySupport)
            it.orderUpdateBySupport = false
        handleOrderStatusUpdateSuccess()
    }

    private val storeNotConfirmedObserver = SocketMethodObserver<String?> {
        it ?: return@SocketMethodObserver
        Timber.e("NewOrderProcessViewModel fired storeNotConfirmedPickupListener")

        if (!isSameOrder(it)) return@SocketMethodObserver

        getOrderDetails(orderModelLD.value?.id) { order ->
            orderModelLD.value = order?.apply {
                shouldStoreConfirm = true
            }
        }

        channel.value = OrderProcessEvent.StoreNotConfirmedPickup

    }

    private val orderDropOffChangedObserver = SocketMethodObserver<String?> {
        it ?: return@SocketMethodObserver
        Timber.e("NewOrderProcessViewModel fired orderDropOffUpdated")
        if (!isSameOrder(it)) return@SocketMethodObserver
        getOrderDetails(orderModelLD.value?.id)
    }


    init {
        storePickupConfirmationUseCase.subscribe(storePickupConfirmationObserver)
        orderPaidSocketListener.subscribe(updateOrderStatusObserver)
        approveDriverReassignListener.subscribe(updateOrderStatusObserver)
        orderPaymentTypeUpdatedSocketListener.subscribe(updateOrderStatusObserver)
        orderDeliveredConfirmationSocketListener.subscribe(updateOrderStatusObserver)
        orderStatusUpdatedSocketListener.subscribe(orderStatusUpdateObserver)
        storePickNoSocketListener.subscribe(storeNotConfirmedObserver)
        orderDropOffUpdatedSocketListener.subscribe(orderDropOffChangedObserver)
        initOrderCancellationState()
        initOrderPaid()
        initOrderPaymentTypeUpdated()
    }

    override fun onCleared() {
        orderStatusUpdatedSocketListener.unsubscribe(orderStatusUpdateObserver)
        storePickupConfirmationUseCase.unsubscribe(storePickupConfirmationObserver)
        orderPaidSocketListener.unsubscribe(updateOrderStatusObserver)
        approveDriverReassignListener.unsubscribe(updateOrderStatusObserver)
        orderPaymentTypeUpdatedSocketListener.unsubscribe(updateOrderStatusObserver)
        orderDeliveredConfirmationSocketListener.unsubscribe(updateOrderStatusObserver)
        storePickNoSocketListener.unsubscribe(storeNotConfirmedObserver)
        orderDropOffUpdatedSocketListener.unsubscribe(orderDropOffChangedObserver)
        orderPaid.unSubscribe()
        orderPaymentTypeUpdated.unSubscribe()
        super.onCleared()
    }
    fun getProfileData(observe: (User) -> Unit) {
        viewModelScope.launch {
            getUserProfileUseCase.invoke(false).collectLatest {
                observe(it)
            }
        }
    }
    private fun initOrderPaymentTypeUpdated() {
        orderPaymentTypeUpdated.onOrderPaymentTypeUpdatedListener(this)
    }

    private fun initOrderPaid() {
        orderPaid.onOrderPaidListener(this)
    }

    private fun initOrderCancellationState() {
        viewModelScope.launch {
            orderCancellationSubscription.orderCancellationStatus.collectLatest {
                Timber.e("orderCancellationStatus $it")
                it ?: return@collectLatest
                cancelOrderJop?.cancel()
                channel.value = OrderProcessEvent.OrderCanceled(it)
            }
        }
    }


    /*init Order Cancellation*/
    fun initOrderCancellation(orderId: String?) {
        orderCancellationSubscription.init(orderId)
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
        initOrderCancellation(orderId)
        viewModelScope.launch {
            if (orderId.isNullOrEmpty()) {
                viewModelScope.launch {
                    orderModelLD.value = null
                }
                return@launch
            }
            handleLoading(true)
            val orderDetailsResource = getOrderDetailsUseCase.invoke(orderId = orderId)
            val it = orderDetailsResource.data
            handleLoading(false)
            val order = mapOrderType(it)
            if (order?.updateOrderStatusIfInvoiceIssued() == true) {
                invokeOrderUpdateStatus()
                return@launch
            }


            //Check Order finished
            val orderStatus = getNextOrderStep()
            Timber.e("getOrderDetails orderStatus:  $orderStatus")
            if (orderStatus >= OrderStatus.DELIVERED) {
                channel.value = OrderProcessEvent.OrderFinished
                return@launch
            }

            orderModelLD.value = order
            callback?.invoke(order)
            updateUnreadMessagesCount()
        }
    }

    fun getOrderCancellationReasons(orderType: Int, orderStatues: Int) {
        handleLoading(true)
        getOrderDetailsUseCase.getCancellationReasons(orderType, orderStatues) {
            handleLoading(false)
            if (it.status == Status.SUCCESS) cancelOrderReasonLiveData.postValue(
                NetworkResource(
                    Status.SUCCESS, data = it.data
                )
            )
            else if (it.status == Status.ERROR) cancelOrderReasonLiveData.postValue(
                NetworkResource.error(
                    it.message
                )
            )
        }
    }

    private fun handleLoading(isLoading: Boolean) {
        channel.value = OrderProcessEvent.HandleLoading(isLoading)
    }

    private fun mapOrderType(order: OrderModel?): OrderModel? {
        val gson = Gson()

        return when (order?.orderType) {
            OrderType.NORMAL.type -> gson.fromJson(gson.toJson(order), NormalOrderModel::class.java)
            OrderType.FOOD.type -> gson.fromJson(gson.toJson(order), FoodOrderModel::class.java)
            OrderType.GROCERY.type -> gson.fromJson(
                gson.toJson(order), GroceryOrderModel::class.java
            )
            OrderType.PHARMACY.type -> gson.fromJson(
                gson.toJson(order), PharmacyOrderModel::class.java
            )
            OrderType.PACKAGE.type -> gson.fromJson(
                gson.toJson(order), PackageOrderModel::class.java
            )
            OrderType.SEARCH.type -> gson.fromJson(gson.toJson(order), SearchOrderModel::class.java)
            OrderType.SERVE.type -> gson.fromJson(gson.toJson(order), ServeOrderModel::class.java)
            OrderType.MERCHANT.type -> gson.fromJson(
                gson.toJson(order), MerchantOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION.type -> gson.fromJson(
                gson.toJson(order), SystemIntegrationCashOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_CASH.type -> gson.fromJson(
                gson.toJson(order), SystemIntegrationCashOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_CASH_SILENT.type -> gson.fromJson(
                gson.toJson(order), SystemIntegrationCashSilentOrderModel::class.java
            )
            OrderType.INTEGRATION.type -> gson.fromJson(
                gson.toJson(order), IntegrationOrderModel::class.java
            )
            OrderType.SYSTEM_INTEGRATION_SILENT.type -> gson.fromJson(
                gson.toJson(order), SystemIntegrationSilentOrderModel::class.java
            )
            else -> order
        }
    }

    fun cancelOrderBySocket(extra: String?, reason: OrderCancelReason, orderid: String) {
        val coroutineContext = Dispatchers.Default
        cancelOrderJop = viewModelScope.launch(coroutineContext) {
            handleLoading(true)
            cancelOrderUseCase.invoke(CancelOrderModel().apply {
                if (!extra.isNullOrEmpty()) cancellationReasonDesc = extra
                cancellationReasonId = "" + reason.id
                orderId = orderid
            }, coroutineContext)
            delay(1 * 1000)
            handleLoading(false)
            orderCancellationSubscription.notifyOrderCancelled(
                OrderCancellationStatus.OrderCancelled(
                    orderid
                )
            )
        }
    }


    sealed class OrderProcessEvent {
        object OrderFinished : OrderProcessEvent()
        object StoreNotConfirmedPickup : OrderProcessEvent()
        class OrderCanceled(val orderCancellationStatus: OrderCancellationStatus?) :
            OrderProcessEvent()

        class SocketError(val message: String) : OrderProcessEvent()
        class HandleLoading(val isLoading: Boolean) : OrderProcessEvent()
    }


    private fun getNextOrderStep(): Int {
        return orderModelLD.value?.orderStatus ?: 0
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
        getOrderDetails(orderModelLD.value?.id)
    }

    fun getOrderPaymentInfo() = OrderPaymentInfoMapper.transform(orderModelLD.value)

    fun getOrderUserInfo() = OrderUserInfoMapper.transform(orderModelLD.value)

    fun showUserConfirmedMode() = showUserConfirmedModeUseCase(ShowUserConfirmedModel().apply {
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

     fun getChatOtherSideInfo() = flow{
            val order = orderModelLD.value
            val profileData = getUserProfileUseCase.getLocaleUserProfileAsync()
            val senderName = profileData.name ?: ""
            val chatInfo = ChatInfo(
                senderName = senderName,
                receiverName = order?.buyerInfo?.fullName ?: "",
                receiverPhone = order?.buyerInfo?.phoneNumber ?: "",
                receiverLocation = OtherSideLocation(
                    order?.dropOffLocation?.latitude ?: 0.0, order?.dropOffLocation?.longitude
                )
            )
         emit(chatInfo)
        }

    private fun updateUnreadMessagesCount() {
        orderModelLD.value?.id?.let { orderId ->
            viewModelScope.launch {
                getUnreadMessagesUseCase.getListOfOrdersUnreadMessagesCount(listOf(orderId)) { list ->
                    if (list.isNotEmpty()) _unreadMessagesCount.postValue(list[0].unReadedMessageCount)
                }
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

    fun createOrderCourierWaitingTime(reasonId: String?, orderId: String?) {
        viewModelScope.launch {
            createOrderCourierWaitingTimeUseCase.invoke(
                CreateOrderCourierWaitingTimeRequestBody(
                    reasonId = reasonId, orderId = orderId
                )
            ).collectLatest {
                Timber.d("createOrderCourierWaitingTimeUseCase: $it")
            }
        }
    }

    fun getGeneralConfigModel() = generalConfigSingle.getGeneralConfigModel()

    fun isFoodRestriction(): Boolean {
        return getGeneralConfigModel().isFoodRestriction()
    }

    fun getVideoTutorialUrl() = getGeneralConfigModel().getVideoTutorialUrl()

    fun isUseIntercomeChat() = getGeneralConfigModel().isUseIntercomeChat()

    override fun onOrderPaid(orderId: String?) {
        if(isSameOrder(orderId))
            refresh()
    }

    private fun refresh() {
        getOrderDetails(getOrderId())
    }

    private fun getOrderId(): String? {
        return orderModelLD.value?.getOrderId()
    }

    override fun onOrderPaymentTypeUpdated(orderId: String?) {
        if(isSameOrder(orderId))
            refresh()
    }

}