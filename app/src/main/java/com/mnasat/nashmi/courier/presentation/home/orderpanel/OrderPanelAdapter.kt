package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.OrdersListAdapter

class OrderPanelAdapter(
    private val listener : OrderPanelListener,
) : OrdersListAdapter<OrderPanelListener>() {

    override fun bindItem(binding: ViewDataBinding, item: OrderItemUiState<OrderPanelListener>?, position: Int) {
        item?.bind(binding , position , listener)
    }

}


