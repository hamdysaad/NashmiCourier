package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus

class PremiumShiftUIState {
    var driverStatus: Int? = 0
    var id: Int? = 0
    var polygon: Polygon? = null
    var rejectDescription: String? = "test"
    var rejectName: Name? = Name()
    var city: Name? = Name()
    var zone: Name? = Name()
    var governorate: Name? = Name()
    var timeFrom: String? = "1:00 PM"
    var timeTo: String? = "2:00 PM"
    var amount: Int? = 100

    fun getStatusName(): Int = when (driverStatus) {
        DriverShiftStatus.Approved.type -> DriverShiftStatus.Approved.nameStatus
        DriverShiftStatus.Reject.type -> DriverShiftStatus.Reject.nameStatus
        DriverShiftStatus.Pending.type -> DriverShiftStatus.Pending.nameStatus
        DriverShiftStatus.Blocked.type -> DriverShiftStatus.Blocked.nameStatus
        else -> {
            DriverShiftStatus.Pending.nameStatus
        }
    }

    fun getBgBorderStatus(): Int = when (driverStatus) {
        DriverShiftStatus.Approved.type -> DriverShiftStatus.Approved.bg_border_status
        DriverShiftStatus.Reject.type -> DriverShiftStatus.Reject.bg_border_status
        DriverShiftStatus.Pending.type -> DriverShiftStatus.Pending.bg_border_status
        DriverShiftStatus.Blocked.type -> DriverShiftStatus.Blocked.bg_border_status
        else -> {
            DriverShiftStatus.Pending.bg_border_status
        }
    }

    fun getBgTopStatus(): Int = when (driverStatus) {
        DriverShiftStatus.Approved.type -> DriverShiftStatus.Approved.bg_top_status
        DriverShiftStatus.Reject.type -> DriverShiftStatus.Reject.bg_top_status
        DriverShiftStatus.Pending.type -> DriverShiftStatus.Pending.bg_top_status
        DriverShiftStatus.Blocked.type -> DriverShiftStatus.Blocked.bg_top_status
        else -> {
            DriverShiftStatus.Pending.bg_top_status
        }
    }

    fun isShowAmountGuaranteed(): Boolean =
        when (driverStatus) {
            DriverShiftStatus.Approved.type, DriverShiftStatus.Pending.type -> true
            else -> false
        }

    fun isRejectedMessage(): Boolean =
        when (driverStatus) {
            DriverShiftStatus.Reject.type, DriverShiftStatus.Blocked.type -> true
            else -> false
        }
}