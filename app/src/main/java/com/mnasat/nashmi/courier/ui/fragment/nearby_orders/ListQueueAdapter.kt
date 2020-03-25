package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.annotation.SuppressLint
import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.utilis.round
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.item_nearby_orders.view.*


class ListQueueAdapter(private val listQueueOrders: ArrayList<Response>, private val mContext: Context, var mListener: OnListQueueOrdersItemClickListener) : Item<ViewHolder>() {

    @SuppressLint("SetTextI18n")
    override fun bind(viewHolder: ViewHolder, position: Int) {
        val listQueueOrderDetails = listQueueOrders[position].order

        viewHolder.itemView.tvName.text = listQueueOrderDetails.pickupLocationDetails.toString()
        viewHolder.itemView.tvServiceFees.text = listQueueOrderDetails.extraFee.toString()
        viewHolder.itemView.tvDeliveryFees.text = listQueueOrderDetails.deliveryFee.toString()
        viewHolder.itemView.tvTotalFees.text = (listQueueOrderDetails.deliveryFee + listQueueOrderDetails.extraFee.toDouble()).toString()

        viewHolder.itemView.tvHeaderTotalDistance.text =
                round(listQueueOrderDetails.distance.toFloat(),1).toString().plus(mContext.getString(R.string.km))



        viewHolder.itemView.setOnClickListener {
            mListener.onListQueueOrdersItemClick(position)
        }
    }

    override fun getLayout(): Int = R.layout.item_nearby_orders


    interface OnListQueueOrdersItemClickListener {
        fun onListQueueOrdersItemClick(position: Int)
    }
}