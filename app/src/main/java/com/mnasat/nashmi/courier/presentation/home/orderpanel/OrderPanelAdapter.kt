package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.content.Context
import android.location.Location
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemQueueOrderBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.base.AppBaseRVAdapter
import com.mnasat.nashmi.courier.presentation.base.BaseRVAdapter
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.home.map.LocationDeterminedLaterDialog
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.loadImage
import kotlinx.android.synthetic.main.fragment_settings.view.*
import kotlinx.android.synthetic.main.item_queue_order.view.*
import kotlinx.android.synthetic.main.item_queue_order.view.order_payment_info_container
import kotlinx.android.synthetic.main.item_queue_order.view.tvOrderType
import kotlinx.android.synthetic.main.item_running_oder.view.*
import kotlinx.android.synthetic.main.new_order_payment_info.*
import kotlinx.android.synthetic.main.new_order_payment_info.view.*
import kotlinx.android.synthetic.main.order_payment_info.view.*

class OrderPanelAdapter(
    val mContext: Context,
    var currentLatLng: ShgardiLatLng?,
    val refresh: () -> Unit,
    val onItemClick: ((OrderModel?) -> Unit)? = null
) : AppBaseRVAdapter<OrderModel?, ItemQueueOrderBinding>(mContext) {

    override val emptylayout: Int
        get() = R.layout.layout_no_orders_queue

    override val itemLayoutRes: Int
        get() = R.layout.item_queue_order

    override fun bindDataViewHolder(
        binding: ItemQueueOrderBinding?,
        item: OrderModel?,
        position: Int
    ) {
        binding?.root?.apply {
            val paymentInfo = item?.getOrderPaymentInfo(false)
            paymentInfo?.controlVisibilityContainers(
                cash_from_user_container_2, cash_to_store_container_2,
                estimated_cost_container_2
            )

            binding.orderPaymentInfo = paymentInfo

            tvNameQueueItem.text =
                item?.getOrderTitle(item.orderType ?: 0, mContext) ?: item?.pickupLocationDetails


            val orderTypeTheme = OrderTypeTheme(item?.orderType ?: OrderType.FOOD)
            tvOrderType.text = mContext.getString(orderTypeTheme.stringText)
            tvOrderType.background =
                AppCompatResources.getDrawable(mContext, orderTypeTheme.backGround)
            tvOrderType.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(
                    mContext,
                    orderTypeTheme.drawableStart
                ), null, null, null
            )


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

            tvUserName.text =
                item?.buyerInfo?.fullName ?: mContext.getString(R.string.customer_name)

            storeName.text =
                item?.pickupLocationDetails ?: mContext.getString(R.string.store)


            if (item?.buyerInfo?.profilePictureUrl != null)
                loadImage(tvUserImage, item.buyerInfo?.profilePictureUrl)

            tvDistanceFromStoreToClient.text = item?.getFromStoreToClientDistanceFormat()

            ll_integration_determined_later.setOnClickListener {
                LocationDeterminedLaterDialog(mContext).showDialog(mContext.getString(R.string.location_determined_later_merchant))
            }

            order_payment_info_container.diamondContainer.setOnClickListener {
                DialogTipsHint().showDialog(context)
            }


            currentLatLng?.let {
                //ADD DISTANCE FROM COURIER TO STORE
                tvDistanceFromCourierToStore.text = item?.getFromCourierToStoreDistanceFormat(it)
                distanceFromCourierToStoreLoading.gone()

                //ADD DISTANCE FROM COURIER TO USER
                tvDistanceFromCourierToClient.text = item?.getFromCourierToClientDistanceFormat(it)
                distanceFromCourierToClientLoading.gone()

            }

            if (item?.orderType in listOf(OrderType.GROCERY, OrderType.PHARMACY, OrderType.SERVE)) {
                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE

                tvOrderNearest.isVisible = item?.orderType != OrderType.SERVE
                tvOrderNearest.text =
                    if (item?.orderType == OrderType.GROCERY) mContext.getString(R.string.order_from_nearest_gorcery) else mContext.getString(
                        R.string.order_from_nearest_pharmacy
                    )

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

    fun setLastLocation(location: ShgardiLatLng?) {
        currentLatLng = location
    }

}


