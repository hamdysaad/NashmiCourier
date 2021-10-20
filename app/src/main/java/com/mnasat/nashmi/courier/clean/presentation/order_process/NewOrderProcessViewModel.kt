package com.mnasat.nashmi.courier.clean.presentation.order_process

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.clean.data.mapper.OrderPaymentInfoMapper
import com.mnasat.nashmi.courier.clean.data.mapper.OrderUserInfoMapper
import com.mnasat.nashmi.courier.clean.domain.useCases.CancelOrderUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.ShowPartnerConfirmedModeUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.UpdateOrderStatusUseCase
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_ORDER_STATE
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class NewOrderProcessViewModel(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase,
    private val signalRService: SignalRService
) : ViewModel() {


    val orderModelLD = MutableLiveData<OrderModel?>()

    private val storePickupConfirmationListener = signalRService.storePickupConfirmation
    private val orderStatusUpdateListener = signalRService.orderStatusUpdated
    private val storeNotConfirmedPickupListener = signalRService.StoreNotConfirmedPickup
    private val orderDropOffUpdated = signalRService.orderDropOffUpdated
    private val isDriverChanged = signalRService.driverChanged

    var isOrderCanceled = signalRService.orderedCanceled
    var isStoreCanceled = signalRService.storeOrderCanceled
    var closeOrderBySystem = signalRService.closeOrderBySystem

    private val channel = Channel<OrderProcessEvent>()
    val channelFlow = channel.receiveAsFlow()

    var job: Job? = null

    init {
        job = viewModelScope.launch {
            storePickupConfirmationListener.asFlow().distinctUntilChanged().collectLatest {
                getOrderDetails(orderModelLD.value?.id.orEmpty())
            }
            orderStatusUpdateListener.asFlow().distinctUntilChanged().collectLatest {
                channel.send(OrderProcessEvent.RefreshOrder)

                if (it.data?.orderUpdateBySupport == true) {
                    it?.data?.orderUpdateBySupport = false
                    if (it.data?.isOrderCompleted() == true) {
                        channel.send(OrderProcessEvent.OrderFinished)
                        return@collectLatest
                    }
                    getOrderDetails(orderModelLD.value?.id.orEmpty())
                }
            }

            storeNotConfirmedPickupListener.asFlow().collectLatest {
                it ?: return@collectLatest
                if (it["orderId"].asString == orderModelLD.value?.id)
                    channel.send(OrderProcessEvent.StoreNotConfirmedPickup)
            }

            orderDropOffUpdated.asFlow().collectLatest {
                it ?: return@collectLatest
                channel.send(OrderProcessEvent.RefreshOrder)
                if (it == orderModelLD.value?.id)
                    getOrderDetails(orderModelLD.value?.id)
            }

            isDriverChanged.asFlow().collectLatest {
                it ?: return@collectLatest
                if (orderModelLD.value?.id == it.orEmpty()) {
                    channel.send(OrderProcessEvent.OrderCanceled)
                }
            }
            isStoreCanceled.asFlow().collectLatest {
                it ?: return@collectLatest
                if (orderModelLD.value?.id == it.orEmpty()) {
                    channel.send(OrderProcessEvent.OrderCanceled)
                }
            }
            closeOrderBySystem.asFlow().collectLatest {
                it ?: return@collectLatest
                if (orderModelLD.value?.id == it.orEmpty()) {
                    channel.send(OrderProcessEvent.OrderCanceled)
                }
            }
        }

    }

    fun invokePartnerUserConfirmed(order: OrderModel) {
        showPartnerConfirmedModeUseCase(ShowPartnerConfirmedModel().apply {
            orderNumber = order.orderNumber
            storeId = order.store?.id
            orderId = order.id
        })
    }


    fun getOrderDetails(orderId: String?) {
        getOrderDetailsUseCase.invoke(orderId = orderId) {
            orderModelLD.value = it
        }
    }

    fun cancelOrderBySocket(model: CancelOrderModel) = cancelOrderUseCase(model)

    override fun onCleared() {
        job?.cancel()
        super.onCleared()
    }

    sealed class OrderProcessEvent {
        object OrderFinished : OrderProcessEvent()
        object RefreshOrder : OrderProcessEvent()
        object StoreNotConfirmedPickup : OrderProcessEvent()
        object OrderCanceled : OrderProcessEvent()
    }


    fun getOrderStatus(): Int? {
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
            status = getOrderStatus()
        })

    fun getOrderPaymentInfo() =
        OrderPaymentInfoMapper.transform(orderModelLD.value)

    fun getOrderUserInfo() = OrderUserInfoMapper.transform(orderModelLD.value)
}