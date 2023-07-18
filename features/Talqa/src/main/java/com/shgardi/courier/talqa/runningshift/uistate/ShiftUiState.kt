package com.shgardi.courier.talqa.runningshift.uistate

import android.view.View
import com.shgardi.basecore.presentation.bases.BaseUiState
import java.util.Locale

internal data class ShiftUiState(
    val zoneName: String,
    val isRunning: Boolean,
    private val monthlySalary: Double,
    private val todayIncome: Double,
    private val timeFrom: String,
    private val timeTo: String
): BaseUiState() {

    val monthlySalaryStr = String.format(Locale.ENGLISH,"%.2f",monthlySalary)
    val todayIncomeStr = String.format(Locale.ENGLISH,"%.2f",todayIncome)


    fun getFromToText(): String {
        return "$timeFrom - $timeTo"
    }

    fun getBeforeStartViewVisibility(): Int {
        return if (isRunning) View.GONE else View.VISIBLE
    }

    fun getRunningViewVisibility(): Int {
        return if (isRunning) View.VISIBLE else View.GONE
    }

}