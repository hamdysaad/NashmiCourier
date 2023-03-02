package com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation

import android.content.Context
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.*
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.basecore.utils.BaseObserver

import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class OrderCancellation @Inject constructor(
    private val orderCanceledSocketListener: OrderCanceledSocketListener,
    private val closedBySystemSocketListener: OrderClosedBySystemSocketListener,
    private val orderDeclinedSocketListener: OrderDeclinedSocketListener,
    private val storeOrderCanceledSocketListener: StoreOrderCanceledSocketListener,
    private val orderReAssignedBySupportSocketListener: OrderReAssignedBySupportSocketListener,
    private val driverChangedSocketListener: OrderDriverChangedSocketListener,
    private val removeOrderFromQueueListSocketListener: RemoveOrderFromQueueListSocketListener,
    private val orderDismissedSocketListener: OrderDismissedSocketListener,
    private val runningShiftSingle : RunningShiftSingle,
    private val approveDriverReassignListener: ApproveDriverReassignListener,
    @ApplicationContext private var context: Context) : BaseObserver<OrderCancellationStatus?>() {

    private val allOrders = HashMap<String, Int>()

    init {
        initOrderDeclinedSocketListener()
        initOrderClosedBySystemSocketListener()
        initOrderCancelledSocketListener()
        initStoreOrderCancelledSocketListener()
        initOrderReasignedBySupportSocketListener()
        initDriverChangedSocketListener()
        initRemoveOrderFromQueueSocketListener()
        initOrderDismissedSocketListener()
        initOnReassignOrderApprovedListener()
    }

    private fun initOnReassignOrderApprovedListener() {
        approveDriverReassignListener.subscribe {
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.OrderReassignRequestApproved(it))
        }
    }

    private fun initOrderDismissedSocketListener() {
        orderDismissedSocketListener.subscribe{
            Timber.e("OnCancelledOrderUseCase removeOrderFromQueueListSocketListener $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.OrderDismissed(it))
        }
    }

    private fun initRemoveOrderFromQueueSocketListener() {
        removeOrderFromQueueListSocketListener.subscribe{
            Timber.e("OnCancelledOrderUseCase removeOrderFromQueueListSocketListener $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.RemoveOrderFromQueue(it))
        }
    }

    private fun initDriverChangedSocketListener() {
        driverChangedSocketListener.subscribe{
            Timber.e("OnCancelledOrderUseCase driverChangedSocketListener $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.DriverChanged(it))
        }
    }

    private fun initOrderReasignedBySupportSocketListener() {
        orderReAssignedBySupportSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.OrderReasigned(it))
        }
    }

    private fun initStoreOrderCancelledSocketListener() {
        storeOrderCanceledSocketListener.subscribe{
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.StoreOrderCancelled(it))
        }
    }

    private fun initOrderCancelledSocketListener() {
        orderCanceledSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.OrderCancelled(it))
        }
    }

    private fun initOrderClosedBySystemSocketListener() {
       closedBySystemSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase partnerOrderCancelledListenerUseCase $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.ClosedBySystem(it))
        }
    }

    private fun initOrderDeclinedSocketListener() {
        orderDeclinedSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase partnerOrderCancelledListenerUseCase $it")
            onOrderCancelledListenerFromSocket(OrderCancellationStatus.OrderDeclined(it))
        }
    }

    private fun onOrderCancelledListenerFromSocket(
        it: OrderCancellationStatus?,
    ) = synchronized(this) {
        it?.let { it1 ->
            handleOnOrderCancelled(it1)
        }
    }

    private fun onOrderCancelled(orderId: OrderCancellationStatus?) = synchronized(this) {
        notifyObservers(orderId)
        runningShiftSingle.refreshActiveShifts()
    }


    private fun handleOnOrderCancelled(state : OrderCancellationStatus?) = synchronized(this) {
        val orderId = state?.orderId
        Timber.e("onOrderCancelled $orderId")
        orderId ?: return@synchronized
        var count = allOrders[orderId] ?: 0
        if (count == 0) {
            //new order
            allOrders[orderId] = ++count
            onOrderCancelled(state)
        }
    }



    fun getContext() = context

    fun onOrderCancelledFromPushNotification(orderId: OrderCancellationStatus?, soundKey: String? = null) =
        synchronized(this) {
            handleOnOrderCancelled(orderId)
        }


    fun notifyOrderCancelled(state: OrderCancellationStatus) {
        onOrderCancelledListenerFromSocket(state)
    }

    fun onNewOrders(orders : List<String>) {
       orders.forEach {
           allOrders.remove(it)
       }
    }

}