package com.mnasat.nashmi.courier.presentation.listeners

import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.DataOrderHistoryItemUiState

interface OnOrderListener {
    fun onMyOrderItemClick(orderOrderItem: DataOrderHistoryItemUiState)
}