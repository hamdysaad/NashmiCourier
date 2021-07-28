package com.mnasat.nashmi.courier.presentation.selectorder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderItem
import kotlinx.android.synthetic.main.item_compensation_order_number.view.*
import java.util.ArrayList

class OrderNumberAdapter(private var orders: ArrayList<OrderItem>,
                         private var mContext: Context,
                         private var mListener: OnItemClickListener
)
    : androidx.recyclerview.widget.RecyclerView.Adapter<OrderNumberAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_compensation_order_number, parent, false)
        return ViewHolder(v)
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

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var tvOrderNumber: TextView = itemView.tvOrderNumberCompensationDialog
        var view: View = itemView.viewItemCompensationDialog


    }

    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
