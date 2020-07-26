package com.mnasat.nashmi.courier.ui.multiple.orderPanel

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragment
import com.mnasat.nashmi.courier.ui.multiple.other.ListQueueAdapter
import com.mnasat.nashmi.courier.utilis.calcDistanceBetweenTwoLocations
import com.mnasat.nashmi.courier.utilis.round
import kotlinx.android.synthetic.main.item_queue_order.view.*

class OrderPanelAdapter(
         val listQueueOrders: ArrayList<QueueItem>,
        private val mContext: Context,
        var mListener: ListQueueAdapter.OnListQueueOrdersItemClickListener
) : Adapter<OrderPanelAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_queue_order, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int {
        return listQueueOrders.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = listQueueOrders[position]
        val currentLatLng = MainActivity.instance?.currentLatLng

        holder.itemView.apply {

            //update UI
            tvNameQueueItem.text = item.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)
            tvDeliveryFee.text = (item.deliveryFee + item.extraFee).toString()
            tvDistanceFromStoreToClient.text = round(item.distance.toFloat(), 1).toString()


            //distance from courier to store
            val distanceToPickup = calcDistanceBetweenTwoLocations(
                    currentLatLng?.latitude,
                    currentLatLng?.longitude,
                    item.pickupLocation.latitude,
                    item.pickupLocation.longitude
            )
            tvDistanceFromCourierToStore.text = round(distanceToPickup, 1).toString()
            tvDistanceFromCourierToClient.text = round(distanceToPickup, 1).toString()

            if (item.orderType == OrderType.GROCERY ||
                    item.orderType == OrderType.PHARMACY) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE
            } else {
                llDistanceFromTo.visibility = View.VISIBLE
                llDistanceTo.visibility = View.GONE
            }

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
                OrderType.NORMAL -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_selective_yellow_view)
                }
                OrderType.MERCHANT -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_merchant_view)
                }
                OrderType.PHARMACY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pharmacy_view)
                    tvOrderNearest.text=context.getString(R.string.order_from_nearest_pharmacy)
                    tvOrderNearest.setTextColor(context.resources.getColor(R.color.mountain_meadow))
                    ivOrderSeparator.setImageResource(R.drawable.ic_pharmacy_item)
                }
                OrderType.GROCERY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_grocery_view)
                    tvOrderNearest.text=context.getString(R.string.order_from_nearest_gorcery)
                    tvOrderNearest.setTextColor(context.resources.getColor(R.color.dark_slate_blue))
                    ivOrderSeparator.setImageResource(R.drawable.ic_garcey_item)
                }

            }

            setOnClickListener {
                mListener.onListQueueOrdersItemClick(position)
            }

        }


    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    }

}


