package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.presentation.home.main.MainFragment
import com.mnasat.nashmi.courier.presentation.utiles.calcDistanceBetweenTwoLocations
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.mnasat.nashmi.courier.presentation.utiles.round
import com.xwray.groupie.Item
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.item_queue_order.view.*


class ListQueueAdapter(private val listQueueOrders: ArrayList<QueueItem>,
                       private val mContext: Context,
                       private var currentLatLng: LatLng?,
                       var mListener: OnListQueueOrdersItemClickListener
) : Item<ViewHolder>() {

    @SuppressLint("SetTextI18n")
    override fun bind(viewHolder: ViewHolder, position: Int) {
        val item = listQueueOrders[position]

        currentLatLng = MainFragment.instance?.currentLatLng

        viewHolder.itemView.apply {
            //update UI

            if (getAppLanguage() == "ar-SA") {
                tvDelivery.text = context.getString(R.string.value)
                tvValue.text = context.getString(R.string.delivery)
            }else{
                tvDelivery.text = context.getString(R.string.delivery)
                tvValue.text = context.getString(R.string.value)
            }


            tvNameQueueItem.text = item.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)
            tvDeliveryFee.text = (item.deliveryFee + item.extraFee.toDouble()).toString()
            tvDistanceFromStoreToClient.text = round(item.distance.toFloat(), 1).toString()
            tvDistanceFromCourierToClient.text = round(item.distance.toFloat(), 1).toString()
            //distance from courier to store
            val distanceToPickup = calcDistanceBetweenTwoLocations(
                    currentLatLng?.latitude,
                    currentLatLng?.longitude,
                    item.pickupLocation.latitude,
                    item.pickupLocation.longitude
            )
            tvDistanceFromCourierToStore.text = round(distanceToPickup, 1).toString()

            if (item.orderType == OrderType.GROCERY || item.orderType == OrderType.PHARMACY) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE
            } else {

                llDistanceFromTo.visibility = View.VISIBLE
                llDistanceTo.visibility = View.VISIBLE
            }

            //customize color
            when (item.orderType) {
                OrderType.PACKAGE -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_orange)
                }
                OrderType.SERVE -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pink)
                }
                 OrderType.FOOD -> {
                     tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_jasper)
                }
                 OrderType.INTEGRATION,
                OrderType.SYSTEM_INTEGRATION,
                OrderType.SYSTEM_INTEGRATION_CASH,
                OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                OrderType.SYSTEM_INTEGRATION_SILENT -> {
                     tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_blue)

                }
                OrderType.SEARCH -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_selective_yellow_view)
                }
                OrderType.MERCHANT -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_merchant_view)
                }
                OrderType.PHARMACY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pharmacy_view)
                    tvOrderNearest.text = context.getString(R.string.order_from_nearest_pharmacy)
                    tvOrderNearest.setTextColor(context.resources.getColor(R.color.mountain_meadow))
                }
                OrderType.GROCERY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_grocery_view)
                    tvOrderNearest.text = context.getString(R.string.order_from_nearest_gorcery)
                    tvOrderNearest.setTextColor(context.resources.getColor(R.color.dark_slate_blue))
                }
                else -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_selective_yellow_view)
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