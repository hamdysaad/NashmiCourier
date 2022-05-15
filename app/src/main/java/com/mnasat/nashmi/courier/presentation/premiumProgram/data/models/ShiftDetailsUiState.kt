package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R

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

    init {
        when (status) {
            DayStatus.Achieved.type -> {
                statusIcon = DayStatus.Achieved.icon
                amountTextColor = R.color.ufo_green
            }
            DayStatus.NotAchieved.type -> statusIcon = DayStatus.NotAchieved.icon
            DayStatus.Pending.type -> statusIcon = DayStatus.Pending.icon
            DayStatus.UpComing.type -> statusIcon = DayStatus.UpComing.icon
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

    fun actualAmount() = actualAmount.toString().plus(" SAR")
}

enum class DayStatus(val type: Int, val icon: Int) {
    Achieved(1, R.drawable.ic_day_achieved),
    NotAchieved(2, R.drawable.ic_day_not_achieved),
    Pending(3, R.drawable.ic_day_pending),
    UpComing(4, R.drawable.ic_day_up_coming),
}