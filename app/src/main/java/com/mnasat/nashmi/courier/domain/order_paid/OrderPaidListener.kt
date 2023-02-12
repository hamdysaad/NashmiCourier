package com.mnasat.nashmi.courier.domain.order_paid

fun interface OrderPaidListener {

    fun onOrderPaid(orderId: String?)
}