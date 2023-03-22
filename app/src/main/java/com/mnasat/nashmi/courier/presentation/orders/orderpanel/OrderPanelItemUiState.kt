package com.mnasat.nashmi.courier.presentation.orders.orderpanel

import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemQueueOrderBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.dialog.DialogTipsHint
import com.mnasat.nashmi.courier.presentation.home.map.LocationDeterminedLaterDialog
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelListener
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.orders.OrderItemModelUiState
import com.mnasat.nashmi.courier.presentation.utiles.loadImage


class OrderPanelItemUiState(private val location: ShgardiLatLng, model: OrderModel) : OrderItemModelUiState<OrderPanelListener>(model) {

    override fun getLayoutRes(): Int = R.layout.item_queue_order

    override fun bind(
        viewDataBinding: ViewDataBinding,
        position: Int,
        listener: OrderPanelListener?
    ) {
        val binding = viewDataBinding as ItemQueueOrderBinding
        val mContext = binding.root.context
        binding.root.apply {
            val paymentInfo = getModel().getOrderPaymentInfo(false)
            paymentInfo.controlVisibilityContainers(
                binding.orderPaymentInfoContainer.cashFromUserContainer2,
                binding.orderPaymentInfoContainer.cashToStoreContainer2,
                binding.orderPaymentInfoContainer.estimatedCostContainer2
            )

            binding.orderPaymentInfo = paymentInfo

            binding.tvNameQueueItem.text = getModel().getOrderTitle(getModel().orderType ?: 0, mContext) ?: getModel().pickupLocationDetails

            val orderTypeTheme = OrderTypeTheme(getModel().orderType ?: OrderType.FOOD)
            binding.tvOrderType.text = mContext.getString(orderTypeTheme.stringText)
            binding.tvOrderType.background = AppCompatResources.getDrawable(mContext, orderTypeTheme.backGround)
            binding.tvOrderType.setCompoundDrawablesRelativeWithIntrinsicBounds(
                AppCompatResources.getDrawable(
                    mContext, orderTypeTheme.drawableStart
                ), null, null, null
            )


            if (getOrderType() == OrderType.MERCHANT) {
                if (getDeliveryFee() == 0.0 && getDistanceTimesR() == 0.0) {
                    binding.llDropoffDistance.visibility = View.GONE
                    binding.llIntegrationDeterminedLater.visibility = View.VISIBLE
                } else {
                    binding.llDropoffDistance.visibility = View.VISIBLE
                    binding.llIntegrationDeterminedLater.visibility = View.GONE
                }
                binding.ivStore.setImageResource(R.drawable.ic_store_red)
            } else {
                binding.llDropoffDistance.visibility = View.VISIBLE
                binding.llIntegrationDeterminedLater.visibility = View.GONE
                binding.ivStore.setImageResource(R.drawable.ic_store_red)
            }
            if (getOrderType() == OrderType.INTEGRATION) {
                binding.ivStore.setImageResource(R.drawable.bask)
                binding.llDropoffDistance.visibility = View.GONE
                binding.llIntegrationDeterminedLater.visibility = View.VISIBLE
            }

            binding.tvUserName.text = getClientName() ?: mContext.getString(R.string.customer_name)

            binding.storeName.text =
                getPickupLocationDetails() ?: mContext.getString(R.string.store)

            getClientProfilePictureUrl()?.let { clientProfileImage ->
                loadImage(binding.tvUserImage, clientProfileImage)
            }

            binding.tvDistanceFromStoreToClient.text =
                getModel().getFromStoreToClientDistanceFormat()

            binding.llIntegrationDeterminedLater.setOnClickListener {
                LocationDeterminedLaterDialog(mContext).showDialog(mContext.getString(R.string.location_determined_later_merchant))
            }

            binding.orderPaymentInfoContainer.diamondContainer.setOnClickListener {
                DialogTipsHint().showDialog(context)
            }


            //ADD DISTANCE FROM COURIER TO STORE
            binding.tvDistanceFromCourierToStore.text = getModel().getFromCourierToStoreDistanceFormat(location)
            binding.distanceFromCourierToStoreLoading.gone()

            //ADD DISTANCE FROM COURIER TO USER
            binding.tvDistanceFromCourierToClient.text = getModel().getFromCourierToClientDistanceFormat(location)
            binding.distanceFromCourierToClientLoading.gone()



            if (getOrderType() in listOf(OrderType.GROCERY, OrderType.PHARMACY, OrderType.SERVE)) {
                binding.llDistanceFromTo.visibility = View.GONE
                binding.llDistanceTo.visibility = View.VISIBLE

                binding.tvOrderNearest.isVisible = getOrderType() != OrderType.SERVE
                binding.tvOrderNearest.text =
                    if (getOrderType() == OrderType.GROCERY) mContext.getString(R.string.order_from_nearest_gorcery) else mContext.getString(
                        R.string.order_from_nearest_pharmacy
                    )

            } else {
                binding.llDistanceFromTo.visibility = View.VISIBLE
                binding.llDistanceTo.visibility = View.GONE
            }

            binding.ivInformation.setOnClickListener { listener?.onInformationHintClick() }

            setOnClickListener {
                listener?.onOrderItemClick(this@OrderPanelItemUiState)
            }

        }
    }

    private fun getPickupLocationDetails() = getModel().pickupLocationDetails
    private fun getClientName() = getModel().buyerInfo?.fullName
    private fun getClientProfilePictureUrl() = getModel().buyerInfo?.profilePictureUrl
    private fun getDistanceTimesR() = getModel().distanceTimesR
    private fun getDeliveryFee() = getModel().deliveryFee
    private fun getOrderType() = getModel().orderType

}
