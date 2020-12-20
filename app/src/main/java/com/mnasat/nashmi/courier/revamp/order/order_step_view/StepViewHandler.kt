package com.mnasat.nashmi.courier.revamp.order.order_step_view

import com.mnasat.nashmi.courier.revamp.order.OrderModel


interface StepViewHandler {

    fun update(order: OrderModel?)

}