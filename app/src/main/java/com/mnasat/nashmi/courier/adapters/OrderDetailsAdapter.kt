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
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.my_orders_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.*
import kotlinx.android.synthetic.main.my_wallet_list_item.view.tvPrice
import kotlinx.android.synthetic.main.order_details_list_item.view.*

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */

class OrderDetailsAdapter(var myOrderList: ArrayList<Response>, var mContext: Context, internal var mListener: OnItemClickListener) : RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderDetailsAdapter.ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.order_details_list_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.tvQuantity.text = myOrderList[position]?.orderNumber
        holder.tvDetails.text = myOrderList[position]?.finalTotal.toString()


        holder.itemView.setOnClickListener {
            mListener.onOrderDetailsItemClick(position)
        }
    }



    override fun getItemCount(): Int {
        return myOrderList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuantity: TextView = itemView.tvQuantity
        val tvDetails: TextView = itemView.tvDetails
        val ivOrderImage: CircleImageView = itemView.ivOrderImage
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
