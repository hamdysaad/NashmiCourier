package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.domain.models.responses.OrderItem

interface OnOrderListener {
    fun onMyOrderItemClick(orderOrderItem: OrderItem)
}