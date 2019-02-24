package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.support.v7.widget.RecyclerView
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView


import com.mnasat.nashmi.courier.R
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

class MyWalletRecyclerAdapter(/*ArrayList<News> newsList,*/mContext: Context, internal var onItemClickListener: OnItemClickListener)/*  this.newsList = newsList;
        this.mContext = mContext;*/ : RecyclerView.Adapter<MyWalletRecyclerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyWalletRecyclerAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.my_wallet_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

    }

    override fun getItemCount(): Int {
        return 5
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
