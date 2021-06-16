package com.mnasat.nashmi.courier.presentation.suggestcomplain

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrdersIdResponse
import kotlinx.android.synthetic.main.order_list_item.view.*

class OrderNumberAdapter(var orderNumberList: List<OrdersIdResponse>) : RecyclerView.Adapter<OrderNumberAdapter.ViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context)
                .inflate(R.layout.order_list_item, parent, false))
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (orderNumberList.isNotEmpty())
            holder.txtOrderName.text = orderNumberList[position].orderNumber
    }

    override fun getItemCount(): Int {
        return orderNumberList.size
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {

        init {
            itemView.setOnClickListener(this)
        }

        val txtOrderName: TextView = itemView.txtOrderName

        override fun onClick(v: View) {
            //mListener.onOrderNumberItemClick(adapterPosition, orderNumberList[adapterPosition])
        }
    }
}