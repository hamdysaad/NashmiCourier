package com.shgardi.courier.talqa.presentation.statistics

import android.content.Context
import androidx.databinding.BindingAdapter
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.courier.talqa.R
import com.triggertrap.seekarc.SeekArc

data class TalqaStatisticsUiState(
    val date: String,
    val earnToday: Int,
    val hoursByNumbers: Int,
    val hoursByBersntage: Int,
    val bonus: String,
    val numberOfAcceptedOrder: String,
    val numberOfAcceptedOrderProgres: Int ,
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
    val earnedTodayBersantage: Int
) : BaseUiState() {
    fun earnTodayString(context: Context) = context.getString(R.string.sar_value,earnToday)
    fun getHoursByNumber(): String = hoursByNumbers.toString()
}