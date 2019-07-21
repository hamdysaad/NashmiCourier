package com.mnasat.nashmi.courier.adapters

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.my_orders.Response
import com.mnasat.nashmi.courier.utilis.convertDateToDay
import com.mnasat.nashmi.courier.utilis.convertDateToMonth
import kotlinx.android.synthetic.main.my_orders_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.tvPrice
import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

const val ORDER_ASSIGNED = 2
const val ORDER_ACCEPTED = 3
const val ORDER_ON_PICKING_UP = 4
const val ORDER_ON_THE_WAY = 5

class MyOrdersRecyclerAdapter(var myOrderList: ArrayList<Response>, var mContext: Context,var mListener: OnItemClickListener) : androidx.recyclerview.widget.RecyclerView.Adapter<MyOrdersRecyclerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_orders_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.tvName.text = myOrderList[position]?.orderNumber
        holder.tvPrice.text = myOrderList[position]?.finalTotal.toString()+ " " + mContext.getString(R.string.sar)
        holder.tvPickUp.text = myOrderList[position]?.pickupDetails
        holder.tvDistination.text = myOrderList[position]?.dropOffDetails
        holder.tvRecived.text = myOrderList[position]?.orderStatus
        if (myOrderList[position].orderStatus == "Submitted")
            holder.ivStatusIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_recived))
        else
            holder.ivStatusIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_cancel))

        if (myOrderList[position].createdAt!=null) {
            holder.tvDateDay.text = convertDateToDay(myOrderList[position].createdAt)
            holder.tvDateMonth.text = convertDateToMonth(myOrderList[position].createdAt)
        }

        holder.itemView.setOnClickListener {
            mListener.onMyOrderItemClick(position)
        }
    }


    override fun getItemCount(): Int {
        return myOrderList.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        val tvDateDay: TextView = itemView.tvDateDay
        val tvDateMonth: TextView = itemView.tvDateMonth
        val tvName: TextView = itemView.tvName
        val tvPickUp: TextView = itemView.tvPickUp
        val tvDistination: TextView = itemView.tvDistination
        val tvRecived: TextView = itemView.tvRecived
        val tvPrice: TextView = itemView.tvPrice
        val ivStatusIcon: ImageView = itemView.ivStatusIcon
    }

    interface OnItemClickListener {
        fun onMyOrderItemClick(position: Int)
    }
}
