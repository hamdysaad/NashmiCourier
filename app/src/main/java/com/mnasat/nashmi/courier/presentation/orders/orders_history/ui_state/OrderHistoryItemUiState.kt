package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener

interface OrderHistoryItemUiState {

    fun getLayoutRes(): Int
    fun bind(item: View?, position: Int, context: Context, mListener: OnOrderListener)
    fun getId(): String
}