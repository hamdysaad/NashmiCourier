package com.shgardi.courier.talqa.shifts_list

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.shgardi.courier.talqa.R

data class TalqaShiftsListUiState(
    var startingDate: String,
    var endingDate: String,
    var shiftsList: List<ShiftItem>
)
data class ShiftItem(
    var shiftStatus: Int,
    var startingTime: Long,
    var endingTime: Long,
    var shiftIncome: String,
    var date: String,
    var shiftId: Int
){

    fun getShiftItemIncome(): String {
        return shiftIncome
    }

    fun isShiftEnded(): Boolean{
        return shiftStatus == TalqaShiftStatusEnum.SHIFT_ENDED.shiftState
    }

    fun isShiftRunning(): Boolean {
        return shiftStatus == TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState
    }

    fun getShiftStatusString(context: Context): String {
        return when (shiftStatus) {
            TalqaShiftStatusEnum.SHIFT_RUNNING.shiftState -> context.getString(R.string.running_shifts)
            TalqaShiftStatusEnum.SHIFT_ENDED.shiftState -> context.getString(R.string.ended_shift)
            TalqaShiftStatusEnum.DAYS_OFF.shiftState -> context.getString(R.string.days_off)
            else  -> context.getString(R.string.has_shift)
        }
    }

    fun getShiftStatsBackground(context: Context): Drawable? {
        return when (shiftStatus) {
            TalqaShiftStatusEnum.SHIFT_ENDED.shiftState -> ContextCompat.getDrawable(context,R.drawable.bg_platinum_5)
            TalqaShiftStatusEnum.DAYS_OFF.shiftState ->ContextCompat.getDrawable(context,R.drawable.bg_misty_rose_5)
            else  -> ContextCompat.getDrawable(context,R.drawable.bg_lightgreen_5)
        }
    }
    fun getShiftStatusColor(context: Context): Int{
        return when (shiftStatus) {
            TalqaShiftStatusEnum.SHIFT_ENDED.shiftState ->ContextCompat.getColor(context,R.color.subtitle)
            TalqaShiftStatusEnum.DAYS_OFF.shiftState -> ContextCompat.getColor(context,R.color.sun_set)
            else  ->  ContextCompat.getColor(context,R.color.green)
        }
    }
}