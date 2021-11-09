package com.mnasat.nashmi.courier.clean.domain.entities

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Parcelable
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class ServeOrderModel : OrderModel(), Serializable, Parcelable {
    override fun getOrderStepBtnText(context: Context?): String? {
        return context?.resources?.getStringArray(R.array.btn_arr_order_service_steps)
            ?.get((orderStatus ?: OrderStatus.ASSIGNING_DRIVER) - 2)
            ?.toString()
    }

    override fun getOrderStepTvText(context: Context?): String? {
        return context?.resources?.getStringArray(R.array.arr_order_service_steps)
            ?.get((orderStatus ?: OrderStatus.ASSIGNING_DRIVER) - 3)
            ?.toString()
    }

    override fun canNavigateToStore() = false

}