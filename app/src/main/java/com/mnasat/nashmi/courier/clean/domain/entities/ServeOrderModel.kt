package com.mnasat.nashmi.courier.clean.domain.entities

import android.content.Context
import android.os.Parcelable
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Parcelize
class ServeOrderModel : OrderModel(), Serializable, Parcelable {

    override fun getOrderStepBtnText(context: Context?): String? {
        if (needInvoice()) {
            return context?.getString(R.string.issue_invoice)
        }

        if(shouldStoreConfirmPickup())
            return context?.getString(R.string.ask_store_confirm_order)


        if (clientShouldPay() && orderStatus == OrderStatus.DELIVERING) {
            return context?.getString(R.string.ask_customer_to_pay)
        }
        if (clientShouldConfirmPickup() && orderStatus == OrderStatus.DELIVERING) {
            return context?.getString(R.string.ask_customer_to_confirm_received)
        }

        return context?.resources?.getStringArray(R.array.btn_arr_order_service_steps)
            ?.get((getStepOrderStatues() ?: OrderStatus.ASSIGNING_DRIVER) - 2)
            ?.toString()
    }

    override fun getOrderStepTvText(context: Context?): String? {
        return context?.resources?.getStringArray(R.array.arr_order_service_steps)
            ?.get((getStepOrderStatues() ?: OrderStatus.ASSIGNING_DRIVER) - 3)
            ?.toString()
    }

    override fun canNavigateToStore() = false

    override fun getNextOrderStep(orderStatues: Int): Int? {

        if ((orderStatus?: 0) == OrderStatus.DRIVER_ASSIGNED) {
            return (orderStatus ?: 0) + 2
        }
        if ((orderStatus
                ?: 0) in OrderStatus.ASSIGNING_DRIVER..OrderStatus.DELIVERING
        ) {
            return (orderStatus ?: 0) + 1
        }
        return null
    }


    override fun getStepOrderStatues():Int
    {
        return if (orderStatus!!>= 5)
            orderStatus!!-1
        else
            orderStatus!!
    }

    override fun getOrderStatuesCount(): Int {
        return 3
    }
}