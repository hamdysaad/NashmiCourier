package com.mnasat.nashmi.courier.presentation.home.orderpanel

import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState

sealed  class OrderPanelUiState {
    object LocationLoading : OrderPanelUiState()
    object LocationError : OrderPanelUiState()
    object OrderQueueLoading : OrderPanelUiState()
    data class OrderQueueSuccess(val ordersList: List<OrderItemUiState<OrderPanelListener>>): OrderPanelUiState()
}
