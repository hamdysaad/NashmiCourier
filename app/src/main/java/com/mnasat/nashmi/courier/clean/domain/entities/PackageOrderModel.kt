package com.mnasat.nashmi.courier.clean.domain.entities

import android.content.Context
import android.os.Parcelable
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class PackageOrderModel : OrderModel(), Serializable, Parcelable {

    override fun needInvoice(): Boolean {
        if (((orderStatus ?: 0) <= OrderStatus.DELIVERING) && !isPaid)
            return true

        return false
    }
}