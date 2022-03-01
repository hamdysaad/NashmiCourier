package com.mnasat.nashmi.courier.presentation.orders.orders_history.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.OrderHistoryItemUiState


class MyOrdersRecyclerAdapter(var mContext: Context, var mListener: OnOrderListener) :
    PagingDataAdapter<OrderHistoryItemUiState, MyOrdersRecyclerAdapter.MyOrdersViewHolder>(
        REPO_COMPARATOR
    ) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrdersViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return MyOrdersViewHolder(v)
    }

    override fun getItemViewType(position: Int): Int {
        return getItem(position)?.getLayoutRes() ?: R.layout.my_orders_list_item_details
    }


    companion object {
        private val REPO_COMPARATOR = object : DiffUtil.ItemCallback<OrderHistoryItemUiState>() {
            override fun areItemsTheSame(
                oldOrderItem: OrderHistoryItemUiState,
                newOrderItem: OrderHistoryItemUiState
            ): Boolean =
                oldOrderItem.getId() == newOrderItem.getId()

            override fun areContentsTheSame(
                oldOrderItem: OrderHistoryItemUiState,
                newOrderItem: OrderHistoryItemUiState
            ): Boolean =
                oldOrderItem.toString() == newOrderItem.toString()
        }
    }

    override fun onBindViewHolder(holder: MyOrdersViewHolder, position: Int) {
        holder.bindItem(getItem(position), position)
        holder.itemView.setOnClickListener {
            getItem(position)?.let { it1 -> mListener.onMyOrderItemClick(it1) }
        }
    }


    inner class MyOrdersViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val context = itemView.context
        private lateinit var order: OrderItem

        fun bindItem(item: OrderHistoryItemUiState?, position: Int) {
            item?.bind(itemView, position, context)

        }
    }


}
