package com.mnasat.nashmi.courier.presentation.home.orderpanel

import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState

interface OrderPanelListener {
    fun onOrderItemClick(item : OrderPanelItemUiState)

    fun onInformationHintClick()
}