package com.mnasat.nashmi.courier.presentation.order_cancellation

import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.shgardi.basecore.utils.SubjectObserver
import dagger.Reusable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject

@Reusable
class OrderCancellationSubscription @Inject constructor(private val orderCancellation : OrderCancellation) {

    private val _orderCancellationStatus = MutableStateFlow<OrderCancellationStatus?>(null)
    val orderCancellationStatus = _orderCancellationStatus.asStateFlow()

    private var orderCancellationObserver: SubjectObserver<OrderCancellationStatus?>?= null

    fun init(orderId : String?) {
        _orderCancellationStatus.value = null
        orderCancellationObserver = SubjectObserver {
            Timber.e("SubjectObserver $it")
            onOrderCancelled(orderId , it)
        }
        orderCancellation.subscribe(orderCancellationObserver)
    }

    private fun onOrderCancelled(orderId: String?, state: OrderCancellationStatus?) {
        Timber.e("onOrderCancelled $orderId , $state" )
        if( orderId == state?.orderId){
            _orderCancellationStatus.value = state
        }
    }

    private fun unsubscribe(){
        orderCancellation.unsubscribe(orderCancellationObserver)
    }

    fun notifyOrderCancelled(orderCancelled: OrderCancellationStatus.OrderCancelled) {
        orderCancellation.notifyOrderCancelled(orderCancelled)
    }


}