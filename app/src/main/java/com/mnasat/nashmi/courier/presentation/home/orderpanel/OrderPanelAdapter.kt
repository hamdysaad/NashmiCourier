package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.content.Context
import android.graphics.drawable.Drawable
import android.location.Location
import android.view.View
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
import kotlinx.android.synthetic.main.new_item_queue_order.view.*
import kotlinx.android.synthetic.main.order_payment_info.view.*

class OrderPanelAdapter(
    val mContext: Context,
    var currentLatLng: Location?,
    val refresh: () -> Unit,
    val onItemClick: ((OrderModel?) -> Unit)? = null
) : AppBaseRVAdapter<OrderModel?, NewItemQueueOrderBinding>(mContext) {


    override val emptylayout: Int
        get() = R.layout.layout_no_orders_queue

    override val itemLayoutRes: Int
        get() = R.layout.new_item_queue_order

    override fun bindDataViewHolder(
        binding: NewItemQueueOrderBinding?,
        item: OrderModel?,
        position: Int
    ) {
        binding?.root?.apply {
            payment_method_container.visibility =
                if (GeneralConfig.instance?.showPaymentType == true) View.VISIBLE else View.GONE
            item?.orderPaymentInfo?.controlVisibilityContainers(
                cash_from_user_container, cash_to_store_container,
                estimated_cost_container, delimiter2
            )
            cash_to_store_value.text = item?.orderPaymentInfo?.getToStoreValue(mContext)
            cash_from_user_value.text = item?.orderPaymentInfo?.getFromUserValue(mContext)
            order_deliver_value.text = item?.orderPaymentInfo?.getDeliveryFee(mContext)
            payment_type_value.text = item?.orderPaymentInfo?.getPaymentType(mContext)
            estimate_order_price_value.text = item?.orderPaymentInfo?.getOrderPriceRange(mContext)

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

            tvNameQueueItem.text = item?.pickupLocationDetails
            tvUserName.text = mContext.getString(R.string.client)

            tvDistanceFromStoreToClient.text = item?.getFromStoreToClientDistanceFormat()

            ll_integration_determined_later.setOnClickListener {
                LocationDeterminedLaterDialog(mContext).showDialog(mContext.getString(R.string.location_determined_later_merchant))
            }

            tvDistanceFromCourierToStore.text =
                item?.getFromCourierToStoreDistanceFormat(currentLatLng?.let {
                    ShgardiLatLng(
                        it.latitude,
                        it.longitude
                    )
                })

            tvDistanceFromCourierToClient.text =
                item?.getFromCourierToClientDistanceFormat(currentLatLng?.let {
                    ShgardiLatLng(
                        it.latitude,
                        it.longitude
                    )
                })

            if (item?.orderType == OrderType.GROCERY ||
                item?.orderType == OrderType.PHARMACY
            ) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE
            } else {
                llDistanceFromTo.visibility = View.VISIBLE
                llDistanceTo.visibility = View.GONE
            }
            setOnClickListener {
                onItemClick?.invoke(item)
            }

        }
    }

    override fun bindEmptyViewHolder(
        holder: BaseRVAdapter<*, *>.EmptyItem,
        resource: Resource<ArrayList<OrderModel?>?>?
    ) {
    }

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

}


