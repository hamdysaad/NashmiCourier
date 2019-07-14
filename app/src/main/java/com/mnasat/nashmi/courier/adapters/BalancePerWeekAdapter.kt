package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.orders_per_year.Response

import java.util.ArrayList


class BalancePerWeekAdapter(private val mContext: Context, var list: ArrayList<Response>, var mListener:OnItemClickListener) : RecyclerView.Adapter<BalancePerWeekAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.balance_per_week_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvRequests.text = list[position].orders.toString()
        holder.tvProfit.text = list[position].profits.toString()
                .plus(" ")
                .plus(mContext.getString(R.string.sar))

        holder.itemView.setOnClickListener {
            mListener.onItemClick(list[position].orderDate)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface OnItemClickListener {
        fun onItemClick(orderDate : String)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        internal var tvRequests: TextView = itemView.findViewById(R.id.tvRequests)
        internal var tvProfit: TextView = itemView.findViewById(R.id.tvProfit)
    }
}
