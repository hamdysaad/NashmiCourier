package com.mnasat.nashmi.courier.presentation.balance.balanceperday


import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrdersPerDayResponse
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*
import java.util.*


class BalancePerDayAdapter(var list: ArrayList<OrdersPerDayResponse?>, var mContext: Context, internal var onItemClickListener: OnItemClickListener)
         : RecyclerView.Adapter<BalancePerDayAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BalancePerDayAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_wallet_list_item, parent, false)

        return ViewHolder(v)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (list.isNotEmpty()){
            holder.tvHashName.text = list[position]?.orderNumber
            holder.tvOrderStatus.text = list[position]?.orderStatusValue
            holder.tvPickupLocation.text = list[position]?.pickupLocationDetails
            holder.tvDropOffLocation.text = list[position]?.dropOffLocationDetails
            holder.tvPrice.text ="" + list[position]?.deliveryFee + " " +mContext.getString(R.string.sar)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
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
