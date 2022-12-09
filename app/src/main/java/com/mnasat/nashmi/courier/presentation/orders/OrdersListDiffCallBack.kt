package com.mnasat.nashmi.courier.presentation.orders

import androidx.recyclerview.widget.DiffUtil

class OrdersListDiffCallBack<LISTENER : Any> : DiffUtil.ItemCallback<OrderItemUiState<LISTENER>>() {

    override fun areItemsTheSame(oldItem: OrderItemUiState<LISTENER>, newItem: OrderItemUiState<LISTENER>) =
        oldItem.areItemsTheSame(newItem)

    override fun areContentsTheSame(oldItem: OrderItemUiState<LISTENER>, newItem: OrderItemUiState<LISTENER>) = oldItem.isContentEquals(newItem)
}
