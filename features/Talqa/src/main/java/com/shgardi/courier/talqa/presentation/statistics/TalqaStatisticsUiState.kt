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
    val bonus: Double,
    val numberOfAcceptedOrder: Int,
    val totalOrders:Int,
    val deliveredOrders: Int,
    val shiftCap:Double,
    val deliveryFee:Double,
    val rejectedOrders: Double,
    val openingDeduction: Double,
) : BaseUiState(){

    fun getOpeningDeductionStr(context: Context): String{
        return context.getString(R.string.sar_value,openingDeduction)
    }

    fun getShiftCap(context: Context):String{
        return context.getString(R.string.sar_value,shiftCap)
    }

    fun getDeleviryFee(context: Context):String{
        return context.getString(R.string.sar_value,deliveryFee)
    }

    fun getBonuses(context: Context):String{
        return context.getString(R.string.sar_value,bonus)
    }
    fun getRejectedOrder(context: Context):String{
        return context.getString(R.string.sar_value,rejectedOrders)
    }

    fun getEarnToday(context: Context):String{
        return context.getString(R.string.sar_value,earnToday)
    }

    var earnedTodayBersantage= ((earnToday/dayPrice)*100).toInt()
}