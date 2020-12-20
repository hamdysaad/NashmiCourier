package com.mnasat.nashmi.courier.revamp.order.order_type

import com.mnasat.nashmi.courier.revamp.order.OrderModel

interface IOrderTypeView {
    fun update(order: OrderModel?)

}