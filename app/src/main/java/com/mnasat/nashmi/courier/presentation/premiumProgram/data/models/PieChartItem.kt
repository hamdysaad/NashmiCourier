package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R

class PieChartItem {
    private var colorRes: Int = R.color.manatee
    private var percentageStr: String = "0%"
    private var titleRes: Int = R.string.undefined
    private var textColor: Int = R.color.manatee

    fun color(colorRes: Int): PieChartItem {
        this.colorRes = colorRes
        return this
    }

    fun percentage(percentage: String): PieChartItem {
        this.percentageStr = percentage
        return this
    }

    fun title(titleRes: Int): PieChartItem {
        this.titleRes = titleRes
        return this
    }

    fun textColor(textColor: Int): PieChartItem {
        this.textColor = textColor
        return this
    }


    fun getColor(context: Context) = ContextCompat.getColor(context, colorRes)

    fun getTitle(context: Context) = context.getString(titleRes)

    fun getPercentage() = percentageStr

    fun getTxtColor(context: Context) = ContextCompat.getColor(context, textColor)

}