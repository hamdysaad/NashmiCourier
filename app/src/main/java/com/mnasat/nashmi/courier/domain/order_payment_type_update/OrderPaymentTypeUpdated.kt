package com.mnasat.nashmi.courier.domain.order_payment_type_update

import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaymentTypeUpdatedSocketListener
import com.shgardi.socket.SocketMethodObserver
import javax.inject.Inject

class OrderPaymentTypeUpdated @Inject constructor(
    private val paymentTypeUpdatedSocketListener: OrderPaymentTypeUpdatedSocketListener
) : SocketMethodObserver<String?> {

    private var listener: OnOrderPaymentTypeUpdatedListener? = null

    fun onOrderPaymentTypeUpdatedListener(listener: OnOrderPaymentTypeUpdatedListener) {
        this.listener = listener
        subscribe()
    }

    private fun subscribe() {
        paymentTypeUpdatedSocketListener.subscribe(this)
    }

    fun unSubscribe() {
        paymentTypeUpdatedSocketListener.unsubscribe(this)
    }


    override fun onChange(data: String?) {
        listener?.onOrderPaymentTypeUpdated(data)
    }

}