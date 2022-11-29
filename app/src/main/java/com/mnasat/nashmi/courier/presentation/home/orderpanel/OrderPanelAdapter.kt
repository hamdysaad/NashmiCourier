package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.content.Context
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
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
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.shgardimap.ShgardiMapLatLng

class OrderPanelAdapter(
    val mContext: Context,
    var currentLatLng: ShgardiMapLatLng?,
    val refresh: () -> Unit,
    val onItemClick: ((OrderModel?) -> Unit)? = null
) : AppBaseRVAdapter<OrderModel?, ItemQueueOrderBinding>(mContext) {

    override val emptylayout: Int
        get() = R.layout.layout_no_orders_queue

    override val itemLayoutRes: Int
        get() = R.layout.item_queue_order

    override fun bindDataViewHolder(
        binding: ItemQueueOrderBinding?, item: OrderModel?, position: Int
    ) {
        binding?.root?.apply {
            val paymentInfo = item?.getOrderPaymentInfo(false)
            paymentInfo?.controlVisibilityContainers(
                binding.orderPaymentInfoContainer.cashFromUserContainer2,
                binding.orderPaymentInfoContainer.cashToStoreContainer2,
                binding.orderPaymentInfoContainer.estimatedCostContainer2
            )

            binding.orderPaymentInfo = paymentInfo

            binding.tvNameQueueItem.text =
                item?.getOrderTitle(item.orderType ?: 0, mContext) ?: item?.pickupLocationDetails


            val orderTypeTheme = OrderTypeTheme(item?.orderType ?: OrderType.FOOD)
            binding.tvOrderType.text = mContext.getString(orderTypeTheme.stringText)
            binding.tvOrderType.background =
                AppCompatResources.getDrawable(mContext, orderTypeTheme.backGround)
            binding.tvOrderType.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(
                    mContext, orderTypeTheme.drawableStart
                ), null, null, null
            )


            if (item?.orderType == OrderType.MERCHANT) {
                if (item.deliveryFee == 0.0 && item.distanceTimesR == 0.0) {
                    binding.llDropoffDistance.visibility = View.GONE
                    binding.llIntegrationDeterminedLater.visibility = View.VISIBLE
                } else {
                    binding.llDropoffDistance.visibility = View.VISIBLE
                    binding.llIntegrationDeterminedLater.visibility = View.GONE
                }
                binding.ivStore.setImageResource(R.drawable.ic_store_location)
            } else {
                binding.llDropoffDistance.visibility = View.VISIBLE
                binding.llIntegrationDeterminedLater.visibility = View.GONE
                binding.ivStore.setImageResource(R.drawable.ic_store_location)
            }
            if (item?.orderType == OrderType.INTEGRATION) {
                binding.ivStore.setImageResource(R.drawable.bask)
                binding.llDropoffDistance.visibility = View.GONE
                binding.llIntegrationDeterminedLater.visibility = View.VISIBLE
            }

            binding.tvUserName.text =
                item?.buyerInfo?.fullName ?: mContext.getString(R.string.customer_name)

            binding.storeName.text =
                item?.pickupLocationDetails ?: mContext.getString(R.string.store)


            if (item?.buyerInfo?.profilePictureUrl != null) loadImage(
                binding.tvUserImage, item.buyerInfo?.profilePictureUrl
            )

            binding.tvDistanceFromStoreToClient.text = item?.getFromStoreToClientDistanceFormat()

            binding.llIntegrationDeterminedLater.setOnClickListener {
                LocationDeterminedLaterDialog(mContext).showDialog(mContext.getString(R.string.location_determined_later_merchant))
            }

            binding.orderPaymentInfoContainer.diamondContainer.setOnClickListener {
                DialogTipsHint().showDialog(context)
            }


            currentLatLng?.let {
                //ADD DISTANCE FROM COURIER TO STORE
                binding.tvDistanceFromCourierToStore.text =
                    item?.getFromCourierToStoreDistanceFormat(it)
                binding.distanceFromCourierToStoreLoading.gone()

                //ADD DISTANCE FROM COURIER TO USER
                binding.tvDistanceFromCourierToClient.text =
                    item?.getFromCourierToClientDistanceFormat(it)
                binding.distanceFromCourierToClientLoading.gone()

            }

            if (item?.orderType in listOf(OrderType.GROCERY, OrderType.PHARMACY, OrderType.SERVE)) {
                binding.llDistanceFromTo.visibility = View.GONE
                binding.llDistanceTo.visibility = View.VISIBLE

                binding.tvOrderNearest.isVisible = item?.orderType != OrderType.SERVE
                binding.tvOrderNearest.text =
                    if (item?.orderType == OrderType.GROCERY) mContext.getString(R.string.order_from_nearest_gorcery) else mContext.getString(
                        R.string.order_from_nearest_pharmacy
                    )

            } else {
                binding.llDistanceFromTo.visibility = View.VISIBLE
                binding.llDistanceTo.visibility = View.GONE
            }
            setOnClickListener {
                onItemClick?.invoke(item)
            }

        }
    }

    override fun bindEmptyViewHolder(
        holder: BaseRVAdapter<*, *>.EmptyItem, resource: NetworkResource<ArrayList<OrderModel?>?>?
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

    fun setLastLocation(location: ShgardiMapLatLng?) {
        currentLatLng = location
    }

}


