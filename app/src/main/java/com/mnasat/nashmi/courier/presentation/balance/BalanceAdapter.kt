package com.mnasat.nashmi.courier.presentation.balance

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrdersPerYearResponse

import java.util.ArrayList


class BalanceAdapter(private val mContext: Context, var list: ArrayList<OrdersPerYearResponse>, var mListener: OnItemClickListener) : androidx.recyclerview.widget.RecyclerView.Adapter<BalanceAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.balance_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvDate.text = list[position].date
        holder.tvEarings.text = list[position].profits.toString()
                .plus(" ")
                .plus(mContext.getString(R.string.sar))
        holder.tvOrders.text = list[position].orders.toString()
        holder.itemView.setOnClickListener {
            mListener.onItemClick(list[position])
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface OnItemClickListener {
        fun onItemClick(orderPerWeek: OrdersPerYearResponse)
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        internal var tvOrders: TextView = itemView.findViewById(R.id.tvOrders)
        internal var tvDate: TextView = itemView.findViewById(R.id.tvDate)
        internal var tvEarings: TextView = itemView.findViewById(R.id.tvEarings)
    }
}
