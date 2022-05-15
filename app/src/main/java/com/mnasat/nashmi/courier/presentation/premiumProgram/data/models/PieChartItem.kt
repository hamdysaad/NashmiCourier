package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R

class PieChartItem {
    private var itemColor: Int = R.color.platinum
    private var percentageStr: String = "0%"
    private var titleRes: Int = R.string.undefined
    private var textColor: Int = R.color.manatee
    private var textSize: Float = 12f

    fun itemColor(colorRes: Int): PieChartItem {
        this.itemColor = colorRes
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

    fun textSize(textSize: Float): PieChartItem {
        this.textSize = textSize
        return this
    }


    fun getColor(context: Context) = ContextCompat.getColor(context, itemColor)

    fun getTitle(context: Context) = context.getString(titleRes)

    fun getPercentage() = percentageStr

    fun getTxtColor(context: Context) = ContextCompat.getColor(context, textColor)

    fun getTitleSize() = textSize

    fun getPercentageSize() = textSize + 2f

}