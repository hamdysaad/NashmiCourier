package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.MyOrdersListItemDateBinding
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class DateOrderHistoryItemUiState(private val date: String) : OrderHistoryItemUiState {

    override fun getLayoutRes(): Int {
        return R.layout.my_orders_list_item_date
    }

    override fun bind(item: View?, position: Int, context: Context, mListener: OnOrderListener) {
        item ?: return

        val binding = DataBindingUtil.bind<MyOrdersListItemDateBinding>(item)
        binding?.dateUiState = this
    }

    override fun getId() = DateUtils.convertDateWithDayName(date)


}