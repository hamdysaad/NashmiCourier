package com.mnasat.nashmi.courier.presentation.home.orderpanel

import com.mnasat.nashmi.courier.presentation.models.OrderModel

sealed class OrderPanelUiState {
    object DriverStatusLoading : OrderPanelUiState()
    object DriverStatusOff : OrderPanelUiState()
    object OrderQueueLoading : OrderPanelUiState()
    data class OrderQueueSuccess(
        val ordersList: List<OrderModel>,
        val driverStatus: DriverStatusUiState
    )
}
