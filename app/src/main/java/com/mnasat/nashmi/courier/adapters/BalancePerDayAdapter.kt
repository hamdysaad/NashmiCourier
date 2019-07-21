package com.mnasat.nashmi.courier.adapters

import android.annotation.SuppressLint
import android.content.Context
import androidx.recyclerview.widget.RecyclerView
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
         : androidx.recyclerview.widget.RecyclerView.Adapter<BalancePerDayAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BalancePerDayAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_wallet_list_item, parent, false)

        return ViewHolder(v)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (list.isNotEmpty()){
            holder.tvHashName.text = list[position].orderNumber
            holder.tvOrderStatus.text = list[position].orderStatusValue
            holder.tvPickupLocation.text = list[position].pickupLocationDetails
            holder.tvDropOffLocation.text = list[position].dropOffLocationDetails
            holder.tvPrice.text ="" + list[position].price + " " +mContext.getString(R.string.sar)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView){
        val tvHashName: TextView = itemView.tvHashName
        val tvPickupLocation : TextView= itemView.tvPlaceName
        val tvDropOffLocation: TextView = itemView.tvPlaceAddress
        val tvOrderStatus : TextView= itemView.tvStatus
        val tvPrice : TextView= itemView.tvPrice

    }

    interface OnItemClickListener {
        fun onClick(pos: Int)

    }
}
