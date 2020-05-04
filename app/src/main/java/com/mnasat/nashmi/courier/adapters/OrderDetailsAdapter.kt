package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView


import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.order_details_item.view.*

import java.util.ArrayList

/**
 * Created by shehab on 1/29/2018.
 */
 val orderItemsImageBaseUrl =NetworkConstants.getBaseUrl() + "ordering/"

class OrderDetailsAdapter(var items: ArrayList<Item>,
                          var mContext: Context,
                          internal var mListener: OnItemClickListener? = null,
                          val orderType: Int = OrderType.NORMAL) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.order_details_item, parent, false)

        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvQuantity.text = items[position].quantity.toString()
        holder.tvDetails.text = items[position].name
        if (items[position].imageUrl != null && items[position].imageUrl.isNotEmpty()) {
            Picasso.get().load(orderItemsImageBaseUrl + items[position].imageUrl).into(holder.ivOrderImage)
        }

        if (orderType == OrderType.MERCHANT) {
            holder.tvQuantity.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            if (mListener == null)
                return@setOnClickListener

            mListener!!.onOrderDetailsItemClick(position)
        }
    }


    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        val tvQuantity: TextView = itemView.tvQuantity
        val tvDetails: TextView = itemView.tvDetails
        val ivOrderImage: ImageView = itemView.ivOrderImage
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
