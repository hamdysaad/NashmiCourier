package com.mnasat.nashmi.courier.clean.domain.entities

import android.content.Context
import android.os.Parcelable
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import kotlinx.android.parcel.Parcelize
import timber.log.Timber
import java.io.Serializable

@Parcelize
class GroceryOrderModel : OrderModel(), Serializable, Parcelable {

    override fun getOrderTitle(context: Context): String =
        context.getString(R.string.order_from_nearest_gorcery)

    override fun needInvoice() = !isInvoiceIssued() && orderStatus == OrderStatus.PICKING_UP

    override fun updateOrderStatusIfInvoiceIssued(): Boolean {
        Timber.e("checkStatus fired in grocery")

        if (priceR != -1.0) {
            if (orderStatus ?: 0 < OrderStateEnum.PICKUP.status) {
                return true
            }
        }
        return false
    }
    override fun hideCancelOrder(): Boolean {
        if((price ?: 0 )!= -1)
            return true
        return super.hideCancelOrder()
    }

}