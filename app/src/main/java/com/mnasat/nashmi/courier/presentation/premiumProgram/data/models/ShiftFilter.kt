package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftSort
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus

class ShiftFilter(
    var type: Int = 0,
    var name: String = "",
    var isSelected: Boolean = true
) {
    fun getBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                if (isSelected) R.drawable.bg_outrageous_orange_10 else R.drawable.bg_isabelline_10,
                null
            )
        }
    }

    fun getTxtColor(context: Context) =
        ContextCompat.getColor(context, if (isSelected) R.color.white else R.color.taupe_gray)

    companion object {
        fun getFilters(context: Context, selectedFilter: Int?): List<ShiftFilter> {
            val filterList = DriverShiftStatus.values().map {
                ShiftFilter(
                    it.type,
                    context.getString(it.nameStatus),
                    selectedFilter == it.type
                )
            }
            val sortList = DriverShiftSort.values().map {
                ShiftFilter(
                    it.type,
                    context.getString(it.nameSort),
                    selectedFilter == it.type
                )
            }

            return filterList + sortList
        }
    }
}