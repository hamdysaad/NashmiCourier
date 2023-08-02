package com.shgardi.courier.talqa.presentation.statistics

import android.content.Context
import androidx.databinding.BindingAdapter
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.courier.talqa.R
import com.triggertrap.seekarc.SeekArc

data class TalqaStatisticsUiState(
    val date: String,
    val earnToday: Int,
    val dayPrice: Int,
    val hoursByNumbers: Int,
    val hoursByBersntage: Int,
    val bonus: String,
    val numberOfAcceptedOrder: Int,
    val totalOrders: Int,
    val deliveredOrders: Int,
    val shiftCap: String,
    val deliveryFee: String,
    val rejectedOrders: String,
    val openingDeduction: String,
    val penaltiesCount: String,
    val penaltiesAmount: String,
    val penaltiesPercentage: Int
) : BaseUiState() {


    fun getEarnToday(context: Context):String{
        return context.getString(R.string.sar_value,earnToday)
    }

    var earnedTodayBersantage= ((earnToday/dayPrice)*100).toInt()
    fun getNoOfAcceptedOrder(): String = numberOfAcceptedOrder.toString()
    fun getHoursByNumber(): String = hoursByNumbers.toString()
    fun getTotalOrder(): String =totalOrders.toString()

    fun gtDeliveredOrder(): String = deliveredOrders.toString()

}