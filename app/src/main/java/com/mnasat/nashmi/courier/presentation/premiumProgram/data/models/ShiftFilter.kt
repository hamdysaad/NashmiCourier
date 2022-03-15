package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus

class ShiftFilter(
    var type: Int = 0,
    var name: String = "",
    var isSelected: Boolean = true
) {
    companion object {
        fun getFilters(context: Context): List<ShiftFilter> {
            return listOf(
                ShiftFilter(DriverShiftStatus.Approved.type, "approved", true),
                ShiftFilter(DriverShiftStatus.Reject.type, "reject", false),
                ShiftFilter(DriverShiftStatus.Pending.type, "pending", false),
                ShiftFilter(DriverShiftStatus.Blocked.type, "blocked", false),
            )
        }
    }
}