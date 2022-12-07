package com.mnasat.nashmi.courier.presentation.home.orderpanel

import com.mnasat.nashmi.courier.presentation.models.OrderModel

sealed class OrderPanelUiState {
    object LocationLoading : OrderPanelUiState()
    object LocationError : OrderPanelUiState()
    object DriverStatusLoading : OrderPanelUiState()
    object EmptyOrders : OrderPanelUiState()
    data class DriverStatusOff(val driverStatus: DriverStatusUiState.DriverStatus?) : OrderPanelUiState()
    object OrderQueueLoading : OrderPanelUiState()
    data class OrderQueueSuccess(
        val ordersList: List<OrderModel>,
        val driverStatus: DriverStatusUiState.DriverStatus?
    ): OrderPanelUiState()
}
