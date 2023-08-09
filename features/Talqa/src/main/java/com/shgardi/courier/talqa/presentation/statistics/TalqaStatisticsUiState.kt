package com.shgardi.courier.talqa.presentation.statistics

import android.content.Context
import com.shgardi.base.utils.datetime.DateTimeUtils.convertMinutesToHoursAndMinutes
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.courier.talqa.R

data class TalqaStatisticsUiState(
    val date: String,
    val earnToday: Int,
    val hoursByNumbers: Double,
    val hoursByPercentage: Int,
    val bonus: String,
    val numberOfAcceptedOrder: String,
    val numberOfAcceptedOrderProgres: Int,
    val totalOrders: String,
    val deliveredOrders: String,
    val shiftCap: String,
    val deliveryFee: String,
    val rejectedOrders: String,
    val openingDeduction: String,
    val penaltiesCount: String,
    val penaltiesAmount: String,
    val penaltiesPercentage: Int,
    val totalOrdersInt: Int,
    val earnedTodayPercentage: Int,
    val remainingAmountToTransfer : Int,
) : BaseUiState() {
    fun earnTodayString(context: Context) = context.getString(R.string.sar_value, earnToday)

    fun remainingAmountToTransferSAR(context: Context)=context.getString(R.string.sar_value, remainingAmountToTransfer)
    fun getHoursByNumber(): String = hoursByNumbers.toString()
    fun getHoursStr(): String {
        val minutesPercent = (((hoursByNumbers.times(100).rem(100)) * 60) / 100).toInt()
        val hoursInMinutes = hoursByNumbers.toInt() * 60
        return convertMinutesToHoursAndMinutes(minutesPercent + hoursInMinutes)
    }
}