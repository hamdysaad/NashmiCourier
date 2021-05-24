package com.mnasat.nashmi.courier.ui.listener

import com.mnasat.nashmi.courier.model.my_orders.Item

interface OnOrderListener {
    fun onMyOrderItemClick(orderItem: Item)
}