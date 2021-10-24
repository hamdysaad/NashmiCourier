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
class PharmacyOrderModel: OrderModel(), Serializable, Parcelable {

    init {
        Timber.e("OrderModel ${PharmacyOrderModel::class.java}")
    }


    override fun getOrderTitle(context: Context): String  = context.getString(R.string.order_from_nearest_pharmacy)

    override fun needInvoice(): Boolean {
        if (((orderStatus ?: 0) <= OrderStatus.DELIVERING) && !isPaid)
            return true

        return false
    }
    override fun updateOrderStatusIfInvoiceIssued(): Boolean {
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