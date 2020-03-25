package com.mnasat.nashmi.courier.adapters

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.order_numbers.OrderNumbersResponse
import com.mnasat.nashmi.courier.model.orders_id.Response
import kotlinx.android.synthetic.main.order_list_item.view.*

class OrderNumberAdapter(var orderNumberList: List<Response>, var mListener: OrderNumberItemClickListener) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderNumberAdapter.ViewHolder>() {

    interface OrderNumberItemClickListener {
        fun onOrderNumberItemClick(position: Int, orderDetails: Response)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context)
                .inflate(R.layout.order_list_item, parent, false))
    }


    override fun onBindViewHolder(holder: OrderNumberAdapter.ViewHolder, position: Int) {
        if (orderNumberList.isNotEmpty())
            holder.txtOrderName.text = orderNumberList[position].orderNumber
    }

    override fun getItemCount(): Int {
        return orderNumberList.size
    }


    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView), View.OnClickListener {

        init {
            itemView.setOnClickListener(this)
        }

        val txtOrderName: TextView = itemView.txtOrderName

        override fun onClick(v: View) {
            mListener.onOrderNumberItemClick(adapterPosition, orderNumberList[adapterPosition])
        }
    }
}