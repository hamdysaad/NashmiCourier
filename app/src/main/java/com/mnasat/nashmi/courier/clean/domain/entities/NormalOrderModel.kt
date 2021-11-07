package com.mnasat.nashmi.courier.clean.domain.entities

import android.os.Parcelable
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import kotlinx.android.parcel.Parcelize
import timber.log.Timber
import java.io.Serializable

@Parcelize
class NormalOrderModel: OrderModel(), Serializable, Parcelable {
    override fun needInvoice() = !isInvoiceIssued() && orderStatus == OrderStatus.PICKING_UP

    override fun updateOrderStatusIfInvoiceIssued(): Boolean {
        Timber.e("checkStatus fired in pharmacy")

        if (priceR != -1.0) {
            if (orderStatus ?: 0 < OrderStateEnum.PICKUP.status) {
                return true
            }
        }
        return false
    }


}