package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView


import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.orders_per_day.Response
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

class BalancePerDayAdapter(var list: ArrayList<Response>, var mContext: Context, internal var onItemClickListener: OnItemClickListener)
         : RecyclerView.Adapter<BalancePerDayAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BalancePerDayAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_wallet_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val tvHashName: TextView = itemView.tvHashName
        val tvPlaceName : TextView= itemView.tvPlaceName
        val tvPlaceAddress: TextView = itemView.tvPlaceAddress
        val tvStatus : TextView= itemView.tvStatus
        val tvPrice : TextView= itemView.tvPrice

    }

    interface OnItemClickListener {
        fun onClick(pos: Int)

    }
}
