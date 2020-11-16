package com.mnasat.nashmi.courier.revamp.home.order_panel

import android.content.Context
import android.graphics.drawable.Drawable
import android.location.Location
import android.view.View
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.databinding.ItemQueueOrderBinding
import com.mnasat.nashmi.courier.revamp.base_integration.AppBaseRVAdapter
import com.mnasat.nashmi.courier.revamp.base_integration.BaseRVAdapter
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.ui.dialogs.LocationDeterminedLaterDialog
import com.mnasat.nashmi.courier.utilis.getAppLanguage
import kotlinx.android.synthetic.main.item_queue_order.view.*

class OrderPanelAdapterV1(
        val mContext: Context,
        var currentLatLng: Location?,
        val refresh: () -> Unit,
        val onItemClick: ((OrderModel?) -> Unit)? = null) : AppBaseRVAdapter<OrderModel?, ItemQueueOrderBinding>(mContext) {


    override val emptylayout: Int
        get() = R.layout.layout_no_orders_queue

    override val itemLayoutRes: Int
        get() = R.layout.item_queue_order

    override fun bindDataViewHolder(binding: ItemQueueOrderBinding?, item: OrderModel?, position: Int) {
        binding?.root?.apply {

            if (getAppLanguage() == "ar-SA") {
                tvDelivery.text = context.getString(R.string.value)
                tvValue.text = context.getString(R.string.delivery)
            } else {
                tvDelivery.text = context.getString(R.string.delivery)
                tvValue.text = context.getString(R.string.value)

            }


            // todo use for merchant order
            //update UI

            tvPaymentType.text = getPaymentTypeText(item?.paymentType ?: PaymentType.Cash)
            ivPaymentMethod.setImageDrawable(setPaymentImage(item?.paymentType ?: PaymentType.Cash))

            cl_payment.visibility = if (GeneralConfig.instance.showPaymentType) View.VISIBLE else View.GONE

            if (item?.orderType == OrderType.MERCHANT) {
                if (item.deliveryFee == 0.0 && item.distance == 0.0) {
                    ll_dropoff_distance.visibility = View.GONE
                    ll_integration_determined_later.visibility = View.VISIBLE
                } else {
                    ll_dropoff_distance.visibility = View.VISIBLE
                    ll_integration_determined_later.visibility = View.GONE
                }
            }
            if (item?.orderType == OrderType.INTEGRATION) {
                ivStore.setImageResource(R.drawable.bask)
                ll_dropoff_distance.visibility = View.GONE
                ll_integration_determined_later.visibility = View.VISIBLE
            }
            tvNameQueueItem.text = item?.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)
//            tvDeliveryFee.text = (item?.deliveryFee + item?.extraFee).toString()
            when (item?.orderType) {
                OrderType.INTEGRATION, OrderType.FOOD -> {
                    tvDeliveryFee.text = item.deliveryFee?.plus(item.extraFee).toString()
                    tvDeliveryFee.textSize = 26f
                    tvSar.visibility = View.VISIBLE
                }
                OrderType.MERCHANT -> {
                    if (item.deliveryFee == 0.0 && item.distance == 0.0) {
                        tvDeliveryFee.text = mContext.getString(R.string.to_be_determined)
                        tvDeliveryFee.textSize = 16f
                        tvSar.visibility = View.GONE
                    } else {
                        tvDeliveryFee.text = item.deliveryFee?.toString()/* if (item.deliveryFeeAfterDiscount == null) (0.0).toString() else item.deliveryFeeAfterDiscount?.toString()*/
                        tvDeliveryFee.textSize = 26f
                        tvSar.visibility = View.VISIBLE
                    }
                }
                else -> {
                    tvDeliveryFee.text = item?.deliveryFee?.plus(item.extraFee).toString()
                    tvDeliveryFee.textSize = 26f
                    tvSar.visibility = View.VISIBLE
                }
            }

            tvDistanceFromStoreToClient.text = item?.getFromStoreToClientDistanceFormat()

            ll_integration_determined_later.setOnClickListener {
                LocationDeterminedLaterDialog(context).showDialog(context.getString(R.string.location_determined_later_merchant))
            }

            tvDistanceFromCourierToStore.text = item?.getFromCourierToStoreDistanceFormat(currentLatLng?.let { LatLng(it.latitude, it.longitude) })

            tvDistanceFromCourierToClient.text = item?.getFromCourierToClientDistanceFormat(currentLatLng?.let { LatLng(it.latitude, it.longitude) })

            if (item?.orderType == OrderType.GROCERY ||
                    item?.orderType == OrderType.PHARMACY) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE
            } else {
                llDistanceFromTo.visibility = View.VISIBLE
                llDistanceTo.visibility = View.GONE
            }

            //customize color
            when (item?.orderType) {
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
                OrderType.PHARMACY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_pharmacy_view)
                    tvOrderNearest.text = context.getString(R.string.order_from_nearest_pharmacy)
                    tvOrderNearest.setTextColor(ContextCompat.getColor(context, R.color.mountain_meadow))
                    ivOrderSeparator.setImageResource(R.drawable.ic_pharmacy_item)
                }
                OrderType.GROCERY -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_cornered_grocery_view)
                    tvOrderNearest.text = context.getString(R.string.order_from_nearest_gorcery)
                    tvOrderNearest.setTextColor(ContextCompat.getColor(context, R.color.dark_slate_blue))
                    ivOrderSeparator.setImageResource(R.drawable.ic_garcey_item)
                }
                OrderType.INTEGRATION, OrderType.NORMAL -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_yellow_cornered_bg)
                    tvOrderNearest.setTextColor(ContextCompat.getColor(context, R.color.black))
                }

                else -> {
                    tvNameQueueItem.setBackgroundResource(R.drawable.top_yellow_cornered_bg)
                    tvOrderNearest.setTextColor(ContextCompat.getColor(context, R.color.white))
                }

            }

            setOnClickListener {
                onItemClick?.invoke(item)
            }

        }
    }

    private fun setPaymentImage(paymentType: Int): Drawable? {
        return when (paymentType) {
            PaymentType.Cash -> context?.getDrawable(R.drawable.ic_cash_queue)
            PaymentType.NWallet, PaymentType.Online -> context?.getDrawable(R.drawable.ic_electronic_queue)
            else -> context?.getDrawable(R.drawable.ic_cash_queue)
        }
    }

    private fun getPaymentTypeText(paymentType: Int): CharSequence? {
        return when (paymentType) {
            PaymentType.Cash -> context?.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context?.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> context?.getString(R.string.paid_with_bank2)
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


