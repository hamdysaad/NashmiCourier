package com.mnasat.nashmi.courier.ui.multiple.other

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragment
import com.mnasat.nashmi.courier.utilis.calcDistanceBetweenTwoLocations
import com.mnasat.nashmi.courier.utilis.round
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.item_queue_order.view.*


class ListQueueAdapter(private val listQueueOrders: ArrayList<QueueItem>,
                       private val mContext: Context,
                       private var currentLatLng: LatLng?,
                       var mListener: OnListQueueOrdersItemClickListener) : Item<ViewHolder>() {

    @SuppressLint("SetTextI18n")
    override fun bind(viewHolder: ViewHolder, position: Int) {
        val item = listQueueOrders[position]

        currentLatLng = MainFragment.instance?.currentLatLng

        viewHolder.itemView.apply {
            //update UI

            tvNameQueueItem.text = item.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)
            tvDeliveryFee.text = (item.deliveryFee + item.extraFee.toDouble()).toString()
            tvDistanceFromStoreToClient.text = round(item.distance.toFloat(), 1).toString()

            //distance from courier to store
            val distanceToPickup = calcDistanceBetweenTwoLocations(
                    currentLatLng?.latitude,
                    currentLatLng?.longitude,
                    item.pickupLocation.latitude,
                    item.pickupLocation.longitude
            )
            tvDistanceFromCourierToStore.text = round(distanceToPickup, 1).toString()


            //customize color
            when (item.orderType) {
                OrderType.PACKAGE -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_orange)
                }
                OrderType.SERVE -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pink)
                }
                OrderType.SEARCH -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_selective_yellow_view)
                }
                OrderType.MERCHANT -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_merchant_view)
                }
            }


        }

        viewHolder.itemView.setOnClickListener {
            mListener.onListQueueOrdersItemClick(position)
        }
    }

    override fun getLayout(): Int = R.layout.item_queue_order


    interface OnListQueueOrdersItemClickListener {
        fun onListQueueOrdersItemClick(position: Int)
    }
}