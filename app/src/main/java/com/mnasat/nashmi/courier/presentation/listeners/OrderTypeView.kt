package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.presentation.models.OrderModel

interface OrderTypeView {
    fun update(order: OrderModel?)

}