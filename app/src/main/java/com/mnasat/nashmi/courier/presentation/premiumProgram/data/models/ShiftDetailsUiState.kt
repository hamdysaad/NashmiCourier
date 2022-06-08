package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DayStatus

class ShiftDetailsUiState(
    var shiftDays: List<DayUiState?>? = null,
    var zoneId: Int? = null
) : PremiumShiftUIState()


class DayUiState(
    var day: String? = null,
    var dayName: String? = null,
    var isActive: Boolean? = null,
    var dayNum: Int? = null,
    var statusIcon: Int? = null,
    var status: Int? = null,
    var actualAmount: Double? = null,
    var amountTextColor: Int? = R.color.manatee
) : PremiumShiftUIState() {

    fun isDisabled(): Boolean {
        return status in listOf(DayStatus.Running.type, DayStatus.UpComing.type)
    }

    fun amountVisibility() = if (isDisabled()) View.GONE else View.VISIBLE

    fun alpha() = if (isDisabled()) 0.5f else 1f

    init {
        when (status) {
            DayStatus.Achieved.type -> {
                statusIcon = DayStatus.Achieved.icon
                amountTextColor = R.color.ufo_green
            }
            DayStatus.NotAchieved.type -> statusIcon = DayStatus.NotAchieved.icon
            DayStatus.Pending.type -> statusIcon = DayStatus.Pending.icon
            DayStatus.UpComing.type -> statusIcon = DayStatus.UpComing.icon
            DayStatus.Running.type -> statusIcon = DayStatus.Pending.icon
        }
    }

    fun getActiveIcon(context: Context): Drawable? = context.resources?.let {
        statusIcon?.let { it1 ->
            VectorDrawableCompat.create(
                it,
                it1,
                null
            )
        }
    }

    fun actualAmount(context: Context) = actualAmount.toString().plus(context.getString(R.string.currency_unit))
}

