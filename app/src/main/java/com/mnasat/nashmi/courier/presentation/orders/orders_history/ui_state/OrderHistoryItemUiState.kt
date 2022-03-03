package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.content.Context
import android.view.View

interface OrderHistoryItemUiState {

    fun getLayoutRes(): Int
    fun bind(item: View?, position: Int, context: Context)
    fun getId(): String
    fun getOrderStatus(): String?
}