package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.model.my_orders.Item

interface OnOrderListener {
    fun onMyOrderItemClick(orderItem: Item)
}