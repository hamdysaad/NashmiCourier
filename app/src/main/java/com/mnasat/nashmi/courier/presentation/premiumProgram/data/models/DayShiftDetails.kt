package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R

data class DayShiftDetails(
    val acceptOrder: Int = 7,
    val actualAmount: Double? = 160.5,
    val cancelOrder: Int = 2,
    val declinedOrder: Int = 2,
    val endDate: String? = "",
    val shiftHours: Int = 0,
    val startDate: String? = "",
    val timeFrom: String? = "",
    val timeOutOrder: Int = 1,
    val timeTo: String? = "",
    val totalAmount: Double? = 189.0,
    val totalOrder: Int = 12
) {
    fun amountStr() = actualAmount.toString()
    fun rejectedStr() = declinedOrder.toString()
    fun canceledStr() = cancelOrder.toString()
    fun timeOutStr() = timeOutOrder.toString()
    fun completedStr() = "${acceptOrder}/${totalOrder}"

    fun getAcceptRatio() = (acceptOrder.toFloat() / totalOrder.toFloat())
    fun getMissedRatio() = 1f - getAcceptRatio()
    fun getMissedColor(context: Context) = ContextCompat.getColor(context, R.color.gray)
    fun getAcceptColor(context: Context) = ContextCompat.getColor(context, R.color.outrageous_orange)

}