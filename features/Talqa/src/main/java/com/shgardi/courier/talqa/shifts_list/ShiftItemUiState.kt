package com.shgardi.courier.talqa.shifts_list

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.shgardi.basecore.data.utils.datetime.DateUtils
import com.shgardi.basecore.data.utils.datetime.DateUtils.convertLongToDate
import com.shgardi.basecore.data.utils.datetime.DateUtils.convertLongToTime
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.utils.toLocalTime
import com.shgardi.basecore.utils.toLocalizedDate
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats.DD_MONTH_YY
import com.shgardi.courier.talqa.dateTimeUtils.DateFormats.TIME_HM_12
import com.shgardi.courier.talqa.dateTimeUtils.DateTimeUtils.format


data class TalqaShiftsListUiState(
    var startingDate: Long?,
    var endingDate: Long?,
    var shiftsList: List<ShiftItemUiState>
):BaseUiState()

data class ShiftItemUiState(
    var shiftStatus: Int,
    var startingTime: Long,
    var endingTime: Long,
    var shiftIncome: String,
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

    fun getStartTime(): String{
        return format(startingTime , TIME_HM_12)
    }

    fun getEndTime(): String{
        return format(endingTime , TIME_HM_12)
    }

    fun getShiftDate(): String {
        return format(startingTime , DD_MONTH_YY)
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
            else  ->  ContextCompat.getColor(context,R.color.medium_sea_green)
        }
    }
}