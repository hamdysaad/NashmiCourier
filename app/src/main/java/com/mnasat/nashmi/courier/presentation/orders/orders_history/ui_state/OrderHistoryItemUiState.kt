package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.view.View

interface OrderHistoryItemUiState {
    
    fun getLayoutRes() : Int
    fun bind(item : View? , position : Int)
    fun getId(): String
}