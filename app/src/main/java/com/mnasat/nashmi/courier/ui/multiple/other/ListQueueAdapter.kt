package com.mnasat.nashmi.courier.ui.multiple.other

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragment
import com.mnasat.nashmi.courier.utilis.calcDistanceBetweenTwoLocations
import com.mnasat.nashmi.courier.utilis.round
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.item_queue_order.view.*


class ListQueueAdapter(private val listQueueOrders: ArrayList<Response>,
                       private val mContext: Context,
                       private var currentLatLng: LatLng?,
                       var mListener: OnListQueueOrdersItemClickListener) : Item<ViewHolder>() {

    @SuppressLint("SetTextI18n")
    override fun bind(viewHolder: ViewHolder, position: Int) {
        val item = listQueueOrders[position]

        currentLatLng = MainFragment.instance?.currentLatLng

        viewHolder.itemView.apply {
            //update UI

            tvNameQueueItem.text = item.order.pickupLocationDetails
            tvUserName.text = item.user.fullName
            tvDeliveryFee.text = (item.order.deliveryFee + item.order.extraFee.toDouble()).toString()
            tvDistanceFromStoreToClient.text = round(item.order.distance.toFloat(), 1).toString()

            //distance from courier to store


            val distanceToPickup = calcDistanceBetweenTwoLocations(
                    currentLatLng?.latitude,
                    currentLatLng?.longitude,
                    item.order.pickupLocation.latitude,
                    item.order.pickupLocation.longitude
            )
            tvDistanceFromCourierToStore.text = round(distanceToPickup, 1).toString()


            //customize color
            when (item.order.orderType.toInt()) {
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
                    tvNameQueueItem.text = item.store?.fullName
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