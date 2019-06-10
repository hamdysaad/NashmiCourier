package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView


import com.mnasat.nashmi.courier.R
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.my_orders_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.tvPrice

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

class MyOrdersRecyclerAdapter(/*ArrayList<News> newsList,*/mContext: Context, internal var mListener: OnItemClickListener)/*  this.newsList = newsList;
        this.mContext = mContext;*/ : RecyclerView.Adapter<MyOrdersRecyclerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyOrdersRecyclerAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_orders_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.btnReOrder.setOnClickListener {
            mListener.onMyOrderItemClick(position)
        }
    }

    override fun getItemCount(): Int {
        return 5
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val tvDateDay: TextView = itemView.tvDateDay
        val tvDateMonth : TextView= itemView.tvDateMonth
        val tvName: TextView = itemView.tvName
        val tvPickUp : TextView= itemView.tvPickUp
        val tvDistination : TextView= itemView.tvDistination
        val tvRecived : TextView= itemView.tvRecived
        val tvPrice : TextView= itemView.tvPrice
        val btnReOrder : Button= itemView.btnReOrder

    }

    interface OnItemClickListener {
        fun onMyOrderItemClick(pos: Int)
    }
}
