package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.view.View
import com.mnasat.nashmi.courier.R

class EmptyOrderHistoryItemUiState()  : OrderHistoryItemUiState {


    override fun getLayoutRes(): Int {
       return R.layout.default_empty_data_layout
    }


    override fun getId(): String = ""

    override fun bind(item: View?, position: Int) {}


}