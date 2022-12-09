package com.mnasat.nashmi.courier.presentation.orders.orderpanel

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelListener
import com.mnasat.nashmi.courier.presentation.orders.OrderItemModelUiState
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState

class OrderPanelNotConnectedUiState : OrderItemUiState<OrderPanelListener> {

    override fun areItemsTheSame(newItem: OrderItemUiState<OrderPanelListener>): Boolean {
        return false
    }

    override fun isContentEquals(newItem: OrderItemUiState<OrderPanelListener>): Boolean {
        return false
    }

    override fun getLayoutRes(): Int = R.layout.layout_not_connected

    override fun bind(viewDataBinding: ViewDataBinding, position: Int, listener: OrderPanelListener?) {}


}