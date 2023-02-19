package com.mnasat.nashmi.courier.domain.order_paid

import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.shgardi.socket.SocketMethodObserver
import javax.inject.Inject

class OrderPaid @Inject constructor(
    private  val orderPaidSocketListener: OrderPaidSocketListener) : SocketMethodObserver<String?> {

    private var listener: OrderPaidListener ?= null


    fun onOrderPaidListener(listener: OrderPaidListener){
        this.listener  = listener
        subscribe()
    }

    private fun subscribe() {
        orderPaidSocketListener.subscribe(this)
    }

    fun unSubscribe() {
        orderPaidSocketListener.unsubscribe(this)
    }

    override fun onChange(data: String?) {
        listener?.onOrderPaid(data)
    }

}