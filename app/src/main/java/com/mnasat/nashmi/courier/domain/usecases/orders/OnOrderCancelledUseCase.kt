package com.mnasat.nashmi.courier.domain.usecases.orders

import android.content.Context
import androidx.lifecycle.asLiveData
import com.mnasat.nashmi.courier.socket.CourierSocket

import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class OnOrderCancelledUseCase @Inject constructor(
    socket: CourierSocket,
    @ApplicationContext private var context: Context) {

    private val allOrders = HashMap<String, Int>()
    private var onOrderCancelledCallback: ((String) -> Unit)? = null

    init {
        socket.orderDeclined.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase partnerOrderCancelledListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }

        socket.closeOrderBySystem.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase partnerOrderCancelledListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }
        socket.orderedCanceled.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }

        socket.orderDismissed.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }

        socket.storeOrderCanceled.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }
        socket.removeOrderFromListQueue.asLiveData().observeForever {
            Timber.e("OnCancelledOrderUseCase closeOrderBySupportListenerUseCase $it")
            onOrderCancelledListenerFromSocket(it)
        }
    }

    private fun onOrderCancelledListenerFromSocket(
        it: String?,
    ) = synchronized(this) {
        it?.let { it1 ->
            handleOnOrderCancelled(it1)
        }
    }

    private fun onOrderCancelled(orderId: String?) = synchronized(this) {

    }


    private fun handleOnOrderCancelled(orderId: String?) = synchronized(this) {
        Timber.e("onOrderCancelled $orderId")
        orderId ?: return@synchronized
        onOrderCancelledCallback?.invoke(orderId)
        var count = allOrders[orderId] ?: 0
        if (count == 0) {
            //new order
            allOrders[orderId] = ++count
            onOrderCancelled(orderId)
        }
    }


    private fun playOrderSound(it: String?, soundKey: String?) = synchronized(this) {}


    fun getContext() = context

    fun onOrderCancelledFromPushNotification(orderId: String?, soundKey: String?) =
        synchronized(this) {
            orderId?.let { onOrderCancelledCallback?.invoke(it) }
            handleOnOrderCancelled(orderId)
        }

    fun setOnOrderCancelCallback(onOrderCancelledCallback: ((String) -> Unit)?) {
        this.onOrderCancelledCallback = onOrderCancelledCallback
    }

    fun onNewOrderReceived(orderId: String) {
        allOrders.remove(orderId)
    }

    fun notifyOrderCancelled(orderId: String) {
        onOrderCancelledListenerFromSocket(orderId)
    }

}