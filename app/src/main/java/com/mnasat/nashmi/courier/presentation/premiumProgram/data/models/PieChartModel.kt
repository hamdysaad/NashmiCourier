package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.toPercentageStr
import ir.mahozad.android.PieChart
import kotlin.math.roundToInt

class PieChartModel {
    private var isAchieved: Boolean = true
    private var percentageRatio: Float = 1f
    private var textSize: Float = 10f

    fun isAchieved(isAchieved: Boolean): PieChartModel {
        this.isAchieved = isAchieved
        return this
    }

    fun percentageRatio(percentageRatio: Float): PieChartModel {
        this.percentageRatio = percentageRatio
        return this
    }

    fun textSize(textSize: Float): PieChartModel {
        this.textSize = textSize
        return this
    }


    private fun getAchievedColor(context: Context) =
        ContextCompat.getColor(context, if (isAchieved) R.color.shamrock else R.color.red_orange)

    private fun getMissedColor(context: Context) = ContextCompat.getColor(context, R.color.platinum)

    fun getCenterLabelTxtSize() = textSize

    fun getAchievedRatioStr(): String {
        return percentageRatio.times(100).roundToInt().toString().plus("%")
    }

    private fun getMissedRatio() = 1f - percentageRatio

    private fun getAchievedRatio() = percentageRatio

    fun getSlices(context: Context) = listOf(
        PieChart.Slice(
            getMissedRatio(),
            getMissedColor(context),
            label = String()
        ),
        PieChart.Slice(
            getAchievedRatio(),
            getAchievedColor(context),
            label = String()
        )
    )

}