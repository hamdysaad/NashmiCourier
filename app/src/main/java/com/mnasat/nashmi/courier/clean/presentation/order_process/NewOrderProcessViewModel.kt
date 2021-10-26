package com.mnasat.nashmi.courier.clean.presentation.order_process

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

class NewOrderProcessViewModel(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val showUserConfirmedModeUseCase: ShowUserConfirmedModeUseCase,
    private val signalRService: SignalRService
) : ViewModel() {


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

    val orderModelLD = MutableLiveData<OrderModel?>()

    private val channel = Channel<OrderProcessEvent>()
    val channelFlow = channel.receiveAsFlow()

    var job: Job? = null

    private val userPaidConfirmationObserver = Observer<JsonObject?> {
        it ?: return@Observer

        val isSameOrder = it.getAsJsonPrimitive("orderId")?.asString?.toString()
            .equals(orderModelLD.value?.id)

        if (isSameOrder) {
            getOrderDetails(orderModelLD.value?.id.orEmpty())
        }

        signalRService.userOrderPaidConfirmation.value = null

    }

    private val storePickupConfirmationObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storePickupConfirmationListener")
        getOrderDetails(orderModelLD.value?.id.orEmpty())

        signalRService.storePickupConfirmation.value = null
    }

    private val orderStatusUpdateObserver = Observer<Resource<OrderModel?>> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderStatusUpdated")

        if (it.data?.orderUpdateBySupport == true)
            it.data?.orderUpdateBySupport = false

        if (it.data?.isOrderCompleted() == true) {
            viewModelScope.launch {
                channel.send(OrderProcessEvent.OrderFinished)
                signalRService.orderStatusUpdated.value = null
            }
            return@Observer
        }
        getOrderDetails(orderModelLD.value?.id.orEmpty())

        signalRService.orderStatusUpdated.value = null

    }

    private val storeNotConfirmedObserver = Observer<JsonObject?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired storeNotConfirmedPickupListener")
        if (it["orderId"].asString == orderModelLD.value?.id)
            viewModelScope.launch {
                channel.send(OrderProcessEvent.StoreNotConfirmedPickup)
            }

        signalRService.StoreNotConfirmedPickup.value = null
    }

    private val orderDropOffChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired orderDropOffUpdated")
        if (it == orderModelLD.value?.id)
            getOrderDetails(orderModelLD.value?.id)

        signalRService.orderDropOffUpdated.value = null
    }


    private val driverChangedObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isDriverChanged")
        if (orderModelLD.value?.id == it.orEmpty()) {
            viewModelScope.launch {
                channel.send(OrderProcessEvent.OrderCanceled)
            }
        }
        signalRService.driverChanged.value = null
    }

    private val orderCanceledObserver = Observer<String?> {
        it ?: return@Observer
        Timber.e("NewOrderProcessViewModel fired isStoreCanceled")
        if (orderModelLD.value?.id == it.orEmpty()) {
            viewModelScope.launch {
                channel.send(OrderProcessEvent.OrderCanceled)
            }
        }
        signalRService.orderedCanceled.value = null
        signalRService.closeOrderBySystem.value = null
        signalRService.storeOrderCanceled.value = null
    }

    init {


        storePickupConfirmationListener.observeForever(storePickupConfirmationObserver)
        isPaidConfirmation.observeForever(userPaidConfirmationObserver)
        paymentMethodUpdated.observeForever(userPaidConfirmationObserver)
        orderStatusUpdateListener.observeForever(orderStatusUpdateObserver)
        storeNotConfirmedPickupListener.observeForever(storeNotConfirmedObserver)
        orderDropOffUpdated.observeForever(orderDropOffChangedObserver)
        isDriverChanged.observeForever(driverChangedObserver)
        isOrderCanceled.observeForever(orderCanceledObserver)
        isStoreCanceled.observeForever(orderCanceledObserver)
        closeOrderBySystem.observeForever(orderCanceledObserver)


    }

    fun invokePartnerUserConfirmed(order: OrderModel) =
        showPartnerConfirmedModeUseCase(ShowPartnerConfirmedModel().apply {
            orderNumber = order.orderNumber
            storeId = order.store?.id
            orderId = order.id
        })


    fun getOrderDetails(orderId: String?) {
        handleLoading(true)
        getOrderDetailsUseCase.invoke(orderId = orderId) {
            if (it?.updateOrderStatusIfInvoiceIssued() == true) {
                viewModelScope.launch {
                    invokeOrderUpdateStatus().asFlow().collectLatest { orderRes ->
                        orderModelLD.value = mapOrderType(orderRes.data)
                        handleLoading(false)
                    }
                }
                return@invoke
            }
            handleLoading(false)
            orderModelLD.value = mapOrderType(it)

        }
    }

    private fun handleLoading(isLoading: Boolean) {
        viewModelScope.launch {
            channel.send(OrderProcessEvent.HandleLoading(isLoading))
        }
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

    fun cancelOrderBySocket(extra: String?, reason: OrderCancelReason) =
        cancelOrderUseCase(CancelOrderModel().apply {
            orderId = orderModelLD.value?.id
            if (!extra.isNullOrEmpty()) cancellationReasonDesc = extra
            cancellationReasonId = "" + reason.id

        })

    override fun onCleared() {
        orderStatusUpdateListener.removeObserver(orderStatusUpdateObserver)
        storePickupConfirmationListener.removeObserver(storePickupConfirmationObserver)
        isPaidConfirmation.removeObserver(userPaidConfirmationObserver)
        paymentMethodUpdated.removeObserver(userPaidConfirmationObserver)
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

    fun invokeOrderUpdateStatus(): LiveData<Resource<OrderModel?>> =
        updateOrderStatusUseCase(UpdateOrderStatusModel().apply {
            orderId = orderModelLD.value?.id
            status = getNextOrderStep()
        })

    fun getOrderPaymentInfo() =
        OrderPaymentInfoMapper.transform(orderModelLD.value)

    fun getOrderUserInfo() = OrderUserInfoMapper.transform(orderModelLD.value)

    fun showUserConfirmedMode(): LiveData<Resource<Boolean?>> =
        showUserConfirmedModeUseCase(ShowUserConfirmedModel().apply {
            buyerId = orderModelLD.value?.buyerId
            orderId = orderModelLD.value?.id
        })
}