package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v4.content.ContextCompat
import android.support.v7.widget.RecyclerView
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView


import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.my_orders.Response
import com.mnasat.nashmi.courier.utilis.convertDateToDay
import com.mnasat.nashmi.courier.utilis.convertDateToMonth
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.my_orders_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.tvPrice

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

class MyOrdersRecyclerAdapter(var myOrderList: ArrayList<Response>, var mContext: Context, internal var mListener: OnItemClickListener) : RecyclerView.Adapter<MyOrdersRecyclerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrdersRecyclerAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_orders_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.tvName.text = myOrderList[position]?.orderNumber
        holder.tvPrice.text = myOrderList[position]?.finalTotal.toString()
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


        holder.btnReOrder.setOnClickListener {
            mListener.onMyOrderItemClick(position)
        }
    }



    override fun getItemCount(): Int {
        return myOrderList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDateDay: TextView = itemView.tvDateDay
        val tvDateMonth: TextView = itemView.tvDateMonth
        val tvName: TextView = itemView.tvName
        val tvPickUp: TextView = itemView.tvPickUp
        val tvDistination: TextView = itemView.tvDistination
        val tvRecived: TextView = itemView.tvRecived
        val tvPrice: TextView = itemView.tvPrice
        val btnReOrder: Button = itemView.btnReOrder
        val ivStatusIcon: ImageView = itemView.ivStatusIcon

    }

    interface OnItemClickListener {
        fun onMyOrderItemClick(pos: Int)
    }
}
