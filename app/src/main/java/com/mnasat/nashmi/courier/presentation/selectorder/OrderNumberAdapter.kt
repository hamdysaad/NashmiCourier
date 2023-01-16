package com.mnasat.nashmi.courier.presentation.selectorder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.databinding.ItemCompensationOrderNumberBinding
import com.mnasat.nashmi.courier.presentation.models.OrderItem

class OrderNumberAdapter(
    private var orders: ArrayList<OrderItem>,
    private var mContext: Context,
    private var mListener: OnItemClickListener
) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderNumberAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCompensationOrderNumberBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val order = orders[position]
        holder.tvOrderNumber.text = order.orderNumber

        holder.itemView.setOnClickListener {
            mListener.onItemClick(position)
        }

    }


    override fun getItemCount(): Int {
        return orders.size
    }

    inner class ViewHolder(itemView: ItemCompensationOrderNumberBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView.root) {
        var tvOrderNumber: TextView = itemView.tvOrderNumberCompensationDialog
        var view: View = itemView.viewItemCompensationDialog


    }

    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
