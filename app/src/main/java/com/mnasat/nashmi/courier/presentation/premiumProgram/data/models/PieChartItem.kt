package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat

class PieChartItem(private val colorRes: Int, val percentage: String, val titleRes: Int) {

    fun getColor(context: Context) = ContextCompat.getColor(context,colorRes)

    fun getTitle(context: Context)=context.getString(titleRes)


}