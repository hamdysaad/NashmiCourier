package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.content.Context
import android.util.Log
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.EmptyOrdersBinding
import com.mnasat.nashmi.courier.databinding.MyOrdersListItemDetailsBinding

class EmptyOrderHistoryItemUiState() : OrderHistoryItemUiState {


    override fun getLayoutRes(): Int {
        return R.layout.empty_orders
    }


    override fun getId(): String = ""
    override fun getOrderStatus(): String? = null

    override fun bind(item: View?, position: Int, context: Context) {
        Log.e("bind", "bind: ")
        item ?: return
        val binding = DataBindingUtil.bind<EmptyOrdersBinding>(item)

    }


}