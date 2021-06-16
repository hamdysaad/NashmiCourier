package com.mnasat.nashmi.courier.presentation.balance.balanceperweek

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.OrdersPerYearResponse
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToDay
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertDateToDayOfWeek
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDate

import java.util.ArrayList


class BalancePerWeekAdapter(
    private val mContext: Context,
    var list: ArrayList<OrdersPerYearResponse>,
    var mListener: OnItemClickListener
) : androidx.recyclerview.widget.RecyclerView.Adapter<BalancePerWeekAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.balance_per_week_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvRequests.text = list[position].orders.toString()
        holder.tvProfit.text = list[position].profits.toString()
            .plus(" ")
            .plus(mContext.getString(R.string.sar))

        holder.tvDayInMonth.text = convertDateToDay(list[position].orderDate!!)
        holder.tvDayInWeek.text = convertDateToDayOfWeek(extractDate(list[position].orderDate!!))

        holder.itemView.setOnClickListener {
            mListener.onItemClick(list[position].orderDate!!)
        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface OnItemClickListener {
        fun onItemClick(orderDate: String)
    }

    inner class ViewHolder(itemView: View) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        internal var tvRequests: TextView = itemView.findViewById(R.id.tvRequest)
        internal var tvProfit: TextView = itemView.findViewById(R.id.tvProfitToday)
        internal var tvDayInMonth: TextView = itemView.findViewById(R.id.tvDayInMonth)
        internal var tvDayInWeek: TextView = itemView.findViewById(R.id.tvDayInWeek)
    }
}
