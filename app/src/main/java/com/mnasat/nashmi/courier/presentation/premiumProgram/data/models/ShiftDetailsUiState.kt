package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class ShiftDetailsUiState(
    var shiftDays: List<DayUiState?>? = null,
    var zoneId: Int? = null
) : PremiumShiftUIState()


class DayUiState(
    var day: String? = null,
    var isDisable: Boolean? = null
) {

    fun getActiveIcon(context: Context): Drawable? {
        if (isDisable == true) {
            return context.resources?.let {
                VectorDrawableCompat.create(
                    it,
                    R.drawable.ic_day_active,
                    null
                )
            }
        } else {
            return context.resources?.let {
                VectorDrawableCompat.create(
                    it,
                    R.drawable.ic_day_not_active,
                    null
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    fun getStartDateP(date: String? = null): String {
        var result = ""
        val day = date?.let { DateUtils.convertDateToDay(it) }
        val month = date?.let { DateUtils.convertDateToMonth(it) }
        val year = date?.let { DateUtils.convertDateToYear(it) }
        result = day.plus(month).plus(",").plus(year)
        return result
    }
}