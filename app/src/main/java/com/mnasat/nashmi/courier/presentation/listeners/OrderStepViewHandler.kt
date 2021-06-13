package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.revamp.order.OrderModel


interface OrderStepViewHandler {

    fun update(order: OrderModel?)

}