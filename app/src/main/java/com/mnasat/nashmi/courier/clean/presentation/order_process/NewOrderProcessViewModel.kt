package com.mnasat.nashmi.courier.clean.presentation.order_process

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.clean.domain.useCases.CancelOrderUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.ShowPartnerConfirmedModeUseCase
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class NewOrderProcessViewModel(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
    private val showPartnerConfirmedModeUseCase: ShowPartnerConfirmedModeUseCase,
    private val signalRService: SignalRService
) : ViewModel() {
    val orderModelLD = MutableLiveData<OrderModel?>()


    private val storePickupConfirmationListener = signalRService.storePickupConfirmation
    private val orderStatusUpdateListener = signalRService.orderStatusUpdated
    val storeNotConfirmedPickupListener = signalRService.StoreNotConfirmedPickup


    private val channel = Channel<OrderProcessEvent>()
    val channelFlow = channel.receiveAsFlow()

    var job: Job? = null

    init {
        job = viewModelScope.launch {
            storePickupConfirmationListener.asFlow().distinctUntilChanged().collectLatest {
                getOrderDetails(orderModelLD.value?.id.orEmpty())
            }
            orderStatusUpdateListener.asFlow().distinctUntilChanged().collectLatest {
                MainActivity.sendRefreshCurrentOrdersBoradCast(context)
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
                channel.send(OrderProcessEvent.StoreNotConfirmedPickup)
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

    sealed class OrderProcessEvent{
        object OrderFinished: OrderProcessEvent()
        object RefreshOrder: OrderProcessEvent()
        object StoreNotConfirmedPickup: OrderProcessEvent()
    }
}