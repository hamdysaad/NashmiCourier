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
            return listOf(
                ShiftFilter(
                    DriverShiftStatus.Approved.type,
                    context.getString(DriverShiftStatus.Approved.nameStatus),
                    selectedFilter == DriverShiftStatus.Approved.type
                ),
                ShiftFilter(
                    DriverShiftStatus.Reject.type,
                    context.getString(DriverShiftStatus.Reject.nameStatus),
                    selectedFilter == DriverShiftStatus.Reject.type
                ),
                ShiftFilter(
                    DriverShiftStatus.Pending.type,
                    context.getString(DriverShiftStatus.Pending.nameStatus),
                    selectedFilter == DriverShiftStatus.Pending.type
                ),
                ShiftFilter(
                    DriverShiftStatus.Completed.type,
                    context.getString(DriverShiftStatus.Completed.nameStatus),
                    selectedFilter == DriverShiftStatus.Completed.type
                ),
                ShiftFilter(
                    DriverShiftStatus.Blocked.type,
                    context.getString(DriverShiftStatus.Blocked.nameStatus),
                    selectedFilter == DriverShiftStatus.Blocked.type
                ),
                ShiftFilter(
                    DriverShiftSort.NEWEST.type,
                    context.getString(DriverShiftSort.NEWEST.nameSort),
                    selectedFilter == DriverShiftSort.NEWEST.type
                ),
                ShiftFilter(
                    DriverShiftSort.OLDEST.type,
                    context.getString(DriverShiftSort.OLDEST.nameSort),
                    selectedFilter == DriverShiftSort.OLDEST.type
                ),
            )
        }
    }
}