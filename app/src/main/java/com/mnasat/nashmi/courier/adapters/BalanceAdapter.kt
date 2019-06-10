package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R

import java.util.ArrayList


class BalanceAdapter(private val mContext: Context,var list: ArrayList<String>) : RecyclerView.Adapter<BalanceAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.balance_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {


    }

    override fun getItemCount(): Int {
        return 5
    }


    interface OnItemClickListener {
        fun onItemClick(view: View, adapterPosition: Int)
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        internal var tvOrders: TextView = itemView.findViewById(R.id.tvOrders)
        internal var tvDate: TextView = itemView.findViewById(R.id.tvDate)
        internal var tvEarings: TextView = itemView.findViewById(R.id.tvEarings)

    }
}
