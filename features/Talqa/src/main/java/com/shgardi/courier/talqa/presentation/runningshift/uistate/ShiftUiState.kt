package com.shgardi.courier.talqa.presentation.runningshift.uistate

import android.content.Context
import android.view.View
import androidx.core.content.ContextCompat
import base.coreresource.BaseColors
import com.shgardi.base.utils.exts.toDecimalPoints
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.utils.formatDecimal
import com.shgardi.courier.talqa.R

internal data class ShiftUiState(
    val programId: Long,
    val zone: ZoneUiState,
    val isRunning: Boolean,
    private val monthlySalary: Double,
    private val todayIncome: Double,
    private val timeFrom: String,
    private val timeTo: String
) : BaseUiState() {

    val monthlySalaryStr = monthlySalary.formatDecimal()
    val todayIncomeStr = todayIncome.toDecimalPoints()


    fun getFromToText(): String {
        return "$timeFrom - $timeTo"
    }

    fun getBeforeStartViewVisibility(): Int {
        return if (isRunning) View.GONE else View.VISIBLE
    }

    fun getRunningViewVisibility(): Int {
        return if (isRunning) View.VISIBLE else View.GONE
    }

    data class ZoneUiState(
        val isInZone: Boolean = false,
        val zoneName: String,
        val isLoading: Boolean = false
    ) {

        fun getZoneStatusVisibility(): Int {
            return if (isLoading) View.INVISIBLE else View.VISIBLE
        }

        fun getProgressBarVisibility(): Int {
            return if (!isLoading) View.INVISIBLE else View.VISIBLE
        }

        fun getZoneStatus(context: Context): String {
            return if (isInZone) context.getString(R.string.label_in_zone) else context.getString(R.string.label_out_of_zone)
        }

        fun getZoneStatusColor(context: Context): Int {
            return ContextCompat.getColor(
                context,
                if (isInZone) BaseColors.medium_sea_green else BaseColors.sun_set
            )
        }
    }


}