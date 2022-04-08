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
    var dayName: String? = null,
    var isDisable: Boolean? = null,
    var dayNum: Int? = null
) : PremiumShiftUIState() {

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

    fun getCustomDate() = day?.indexOfFirst { it == 'T' }?.let { day?.substring(0, it) }

}