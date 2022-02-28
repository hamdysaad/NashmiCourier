package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.databinding.MyOrdersListItemDetailsBinding

class DataOrderHistoryItemUiState(private val item : OrderHistoryApiModel?)  :
    OrderHistoryItemUiState {
    override fun getLayoutRes(): Int {
        return R.layout.my_orders_list_item_details
    }

    override fun bind(item: View?, position: Int) {

        item ?: return

        val binding = DataBindingUtil.bind<MyOrdersListItemDetailsBinding>(item)


    }

    override fun getId(): String {
        return item?.id ?: ""
    }


}