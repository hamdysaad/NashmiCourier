package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.presentation.models.OrderModel


interface OrderStepViewHandler {

    fun update(order: OrderModel?)

}