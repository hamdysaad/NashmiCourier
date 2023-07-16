package com.shgardi.courier.talqa.runningshift.uistate

import android.view.View

internal data class ShiftUiState(
    val zone: ZoneUiState,
    val isRunning: Boolean,
    val remainingTimeToStart: String,
    val monthlySalary: Double,//TODO Talqa, check if it will be casted to int or not
    val todayIncome: Double,//TODO Talqa, check if it will be casted to int or not
    val remainingTimeToEnd: String,
) {

    val monthlySalaryStr = monthlySalary.toString()
    val todayIncomeStr = todayIncome.toString()

    //TODO Talqa don't forget
    fun getFromToText(): String {
        return "9:500 PM - 9:00 PM"
    }

    fun getBeforeStartViewVisibility(): Int {
        return if (isRunning) View.GONE else View.VISIBLE
    }

    fun getRunningViewVisibility(): Int {
        return if (isRunning) View.VISIBLE else View.GONE
    }

}