package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.OrderHistoryItemUiState

interface OnOrderListener {
    fun onMyOrderItemClick(orderOrderItem: OrderHistoryItemUiState)
}