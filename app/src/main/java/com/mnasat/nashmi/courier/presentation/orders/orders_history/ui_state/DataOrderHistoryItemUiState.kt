package com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state

import android.content.Context
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.databinding.MyOrdersListItemDetailsBinding
import com.mnasat.nashmi.courier.domain.models.bindingmodels.OrderTypeTheme
import com.mnasat.nashmi.courier.presentation.listeners.OnOrderListener
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.DATE_WITH_DASHES_AND_TIME_12_FORMAT
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.simpleDateFormat
import com.mnasat.nashmi.courier.to2DigitString

class DataOrderHistoryItemUiState(private val item: OrderHistoryApiModel?) :
    OrderHistoryItemUiState {

    override fun getLayoutRes(): Int {
        return R.layout.my_orders_list_item_details
    }

    override fun bind(item: View?, position: Int, context: Context, mListener: OnOrderListener) {
        item ?: return
        val binding = DataBindingUtil.bind<MyOrdersListItemDetailsBinding>(item)
        binding?.dataUiState = this
        binding?.tvRecived?.setCompoundDrawablesRelativeWithIntrinsicBounds(
            orderStatusDrawable(),
            0,
            0,
            0
        )
        //binding?.ivStatusIcon?.setImageResource(orderStatusDrawable())
        orderTheme(binding, context)

        binding?.root?.setOnClickListener {
            mListener.onMyOrderItemClick(this)
        }
    }

    fun getOrderStatus(): String = item?.orderStatus.toString()

    override fun getId(): String {
        return item?.id ?: ""
    }

    fun getOrderNumber(): String {
        return item?.orderNumber ?: ""
    }

    fun getOrderTime() =
        item?.createdAt?.let {
            DateUtils.convertServerDateWithFormat(
                it,
                simpleDateFormat(DATE_WITH_DASHES_AND_TIME_12_FORMAT)
            )
        } ?: ""

    fun getPickUpDetails(): String = item?.pickupDetails ?: ""
    fun getDropOffDetails(): String = item?.dropOffAddress ?: ""
    fun getFinalTotal(): String = item?.finalTotal?.to2DigitString()  ?: "0"
    fun getCourierRate(): String = item?.buyerRateCourierValue?.toString() ?: ""
    fun isCourierRated(): Boolean = item?.buyerRateCourierValue != null

    private fun orderStatusDrawable(): Int =
        if (item?.orderStatus in arrayOf(
                ORDER_STATUS_CANCELLED,
                ORDER_CANCELLED_BY_SYSTEM,
                ORDER_CANCELLED_BY_SUPPORT,
                ORDER_CANCELLED_BY_PARTNER
            )
        )
            R.drawable.ic_cancel
        else
            R.drawable.ic_recived

    fun orderStatusText(context: Context): String = when (item?.orderStatus) {
        ORDER_SUBMITTED ->
            context.getString(R.string.order_submit)
        ORDER_ASSIGNING ->
            context.getString(R.string.order_assiging)
        ORDER_PICKING_UP ->
            context.getString(R.string.order_picking_up)
        ORDER_ACCEPTED ->
            context.getString(R.string.order_is_accepted)
        ORDER_DELIVERING ->
            context.getString(R.string.order_delivering)
        ORDER_DELIVERED ->
            context.getString(R.string.order_delivered)
        ORDER_CANCELLED ->
            context.getString(R.string.order_cancelled)
        ORDER_CANCELLED_BY_SYSTEM ->
            context.getString(R.string.order_cancelled_by_system)
        ORDER_CANCELLED_BY_SUPPORT ->
            context.getString(R.string.order_cancelled_by_support)
        ORDER_CANCELLED_BY_PARTNER -> context.getString(R.string.order_cancelled_by_partner)
        CancelledByShgardi ->
             context.resources.getString(R.string.cancelled_by_shgardi)
        else ->
            context.getString(R.string.order_cancelled)
    }

    fun orderTheme(binding: MyOrdersListItemDetailsBinding?, context: Context) {
        val orderTypeTheme = OrderTypeTheme(item?.orderType ?: OrderType.FOOD)
        binding?.tvOrderType?.text = context.getString(orderTypeTheme.stringText)
        binding?.tvOrderType?.background =
            AppCompatResources.getDrawable(context, orderTypeTheme.backGround)
        binding?.tvOrderType?.setCompoundDrawablesRelativeWithIntrinsicBounds(
            AppCompatResources.getDrawable(
                context,
                orderTypeTheme.drawableStart
            ), null, null, null
        )


    }

    fun getOrderId(): String? = item?.id

}