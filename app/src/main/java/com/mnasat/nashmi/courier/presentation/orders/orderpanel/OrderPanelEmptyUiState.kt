package com.mnasat.nashmi.courier.presentation.orders.orderpanel

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelListener
import com.mnasat.nashmi.courier.presentation.orders.OrderItemModelUiState
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState

class OrderPanelEmptyUiState : OrderItemUiState<OrderPanelListener> {

    override fun areItemsTheSame(newItem: OrderItemUiState<OrderPanelListener>): Boolean {
        return false
    }

    override fun isContentEquals(newItem: OrderItemUiState<OrderPanelListener>): Boolean {
        return false
    }

    override fun getLayoutRes(): Int = R.layout.layout_no_orders_queue

    override fun bind(viewDataBinding: ViewDataBinding, position: Int, listener: OrderPanelListener?) {}


}