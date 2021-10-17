package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.content.Context
import android.graphics.drawable.Drawable
import android.location.Location
import android.view.View
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.NewItemQueueOrderBinding
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.base.AppBaseRVAdapter
import com.mnasat.nashmi.courier.presentation.base.BaseRVAdapter
import com.mnasat.nashmi.courier.presentation.home.map.LocationDeterminedLaterDialog
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import kotlinx.android.synthetic.main.layout_order_price_range.view.*
import kotlinx.android.synthetic.main.new_item_queue_order.view.*

class OrderPanelAdapter(
        val mContext: Context,
        var currentLatLng: Location?,
        val refresh: () -> Unit,
        val onItemClick: ((OrderModel?) -> Unit)? = null) : AppBaseRVAdapter<OrderModel?, NewItemQueueOrderBinding>(mContext) {


    override val emptylayout: Int
        get() = R.layout.layout_no_orders_queue

    override val itemLayoutRes: Int
        get() = R.layout.new_item_queue_order

    override fun bindDataViewHolder(binding: NewItemQueueOrderBinding?, item: OrderModel?, position: Int) {
        binding?.root?.apply {


            // todo use for merchant order
            //update UI

            tvPaymentType.text = getPaymentTypeText(item?.paymentType ?: PaymentType.Cash)
            //ivPaymentMethod.setImageDrawable(setPaymentImage(item?.paymentType ?: PaymentType.Cash))

            cl_payment.visibility = if (GeneralConfig.instance?.showPaymentType == true) View.VISIBLE else View.GONE

            if (item?.orderType == OrderType.MERCHANT) {
                if (item.deliveryFee == 0.0 && item.distanceTimesR == 0.0) {
                    ll_dropoff_distance.visibility = View.GONE
                    ll_integration_determined_later.visibility = View.VISIBLE
                } else {
                    ll_dropoff_distance.visibility = View.VISIBLE
                    ll_integration_determined_later.visibility = View.GONE
                }
                ivStore.setImageResource(R.drawable.ic_store_location)
            } else {
                ll_dropoff_distance.visibility = View.VISIBLE
                ll_integration_determined_later.visibility = View.GONE
                ivStore.setImageResource(R.drawable.ic_store_location)
            }
            if (item?.orderType == OrderType.INTEGRATION) {
                ivStore.setImageResource(R.drawable.bask)
                ll_dropoff_distance.visibility = View.GONE
                ll_integration_determined_later.visibility = View.VISIBLE
            }

            if (item?.orderType == OrderType.FOOD) {
                delimiter1.visibility = View.VISIBLE
                store_paid_required.visibility = View.VISIBLE
                store_paid_required.text = item.getCourierPayToStore(mContext)
            }

            tvNameQueueItem.text = item?.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)
//            tvDeliveryFee.text = (item?.deliveryFee + item?.extraFee).toString()


            item?.setupDeliveryFee(mContext, tvDeliveryFee, tvSar)


            tvDistanceFromStoreToClient.text = item?.getFromStoreToClientDistanceFormat()

            ll_integration_determined_later.setOnClickListener {
                LocationDeterminedLaterDialog(mContext).showDialog(mContext.getString(R.string.location_determined_later_merchant))
            }

            tvDistanceFromCourierToStore.text = item?.getFromCourierToStoreDistanceFormat(currentLatLng?.let { ShgardiLatLng(it.latitude, it.longitude) })

            tvDistanceFromCourierToClient.text = item?.getFromCourierToClientDistanceFormat(currentLatLng?.let { ShgardiLatLng(it.latitude, it.longitude) })

            if (item?.orderType == OrderType.GROCERY ||
                    item?.orderType == OrderType.PHARMACY) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE
            } else {
                llDistanceFromTo.visibility = View.VISIBLE
                llDistanceTo.visibility = View.GONE
            }

//            if (item?.needEstimatePrice() == true) {
//                include_layout_order_range.visibility = View.VISIBLE
//                view1w1.visibility = View.VISIBLE
//                tv_order_price_range.text = item.extractOrderPriceRange(mContext)
//            } else {
//                include_layout_order_range.visibility = View.GONE
//                view1w1.visibility = View.GONE
//            }


//            //customize color
//            when (item?.orderType) {
//                OrderType.PACKAGE -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_orange)
//                }
//                OrderType.SERVE -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pink)
//                }
//                OrderType.SEARCH -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_selective_yellow_view)
//                }
//
//                OrderType.FOOD -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_jasper)
//
//                }
//                OrderType.INTEGRATION,
//                OrderType.SYSTEM_INTEGRATION,
//                OrderType.SYSTEM_INTEGRATION_CASH,
//                OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
//                OrderType.SYSTEM_INTEGRATION_SILENT -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_blue)
//
//                }
//
//                OrderType.MERCHANT -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_merchant_view)
//                }
//                OrderType.PHARMACY -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pharmacy_view)
//                    tvOrderNearest.text = mContext.getString(R.string.order_from_nearest_pharmacy)
//                    tvOrderNearest.setTextColor(ContextCompat.getColor(mContext, R.color.mountain_meadow))
//                    ivOrderSeparator.setImageResource(R.drawable.ic_pharmacy_item)
//                }
//                OrderType.GROCERY -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_grocery_view)
//                    tvOrderNearest.text = mContext.getString(R.string.order_from_nearest_gorcery)
//                    tvOrderNearest.setTextColor(ContextCompat.getColor(mContext, R.color.dark_slate_blue))
//                    ivOrderSeparator.setImageResource(R.drawable.ic_garcey_item)
//                }
//                OrderType.NORMAL -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_yellow_cornered_bg)
//                    tvOrderNearest.setTextColor(ContextCompat.getColor(mContext, R.color.black))
//                }
//
//                else -> {
//                    tvNameQueueItem.setBackgroundResource(R.drawable.top_yellow_cornered_bg)
//                    tvOrderNearest.setTextColor(ContextCompat.getColor(mContext, R.color.white))
//                }
//            }

            setOnClickListener {
                onItemClick?.invoke(item)
            }

        }
    }

    private fun setPaymentImage(paymentType: Int): Drawable? {
        return when (paymentType) {
            PaymentType.Cash -> mContext?.getDrawable(R.drawable.ic_cash_queue)
            PaymentType.NWallet, PaymentType.Online -> mContext?.getDrawable(R.drawable.ic_electronic_queue)
            else -> mContext?.getDrawable(R.drawable.ic_cash_queue)
        }
    }

    private fun getPaymentTypeText(paymentType: Int): CharSequence? {
        return when (paymentType) {
            PaymentType.Cash -> mContext?.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> mContext?.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> mContext?.getString(R.string.paid_with_bank2)
            else -> context?.getString(R.string.paid_with_cash2)
        }
    }

    override fun bindEmptyViewHolder(holder: BaseRVAdapter<*, *>.EmptyItem, resource: Resource<ArrayList<OrderModel?>?>?) {}


    override fun onRetry() {
        refresh.invoke()
    }

    fun addItem(orderModel: OrderModel?) {

        orderModel ?: return

        resource?.data?.let {
            it.add(orderModel)

            resource?.status = Status.SUCCESS

            getItems()?.let { items ->
                notifyItemInserted(items.size)
            }

        }

    }

    fun removeItem(orderId: String?) {

        resource?.data?.let { list ->

            list.iterator()?.let { itr ->

                var index = -1
                while (itr.hasNext()) {
                    index++
                    itr.next()?.let { orderModel ->
                        if (orderModel.id == orderId) {
                            itr.remove()
                            resource?.status = if (list.size > 0) Status.SUCCESS else Status.EMPTY
                            notifyItemRemoved(index)
                        }
                    }
                }
            }
        }

    }


}


