package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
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
    var createdAt: String? = "2022-03-15T14:45:50.014Z"

    fun getStatusName(): Int = when (driverStatus) {
        DriverShiftStatus.Approved.type -> DriverShiftStatus.Approved.nameStatus
        DriverShiftStatus.Reject.type -> DriverShiftStatus.Reject.nameStatus
        DriverShiftStatus.Pending.type -> DriverShiftStatus.Pending.nameStatus
        DriverShiftStatus.Blocked.type -> DriverShiftStatus.Blocked.nameStatus
        else -> {
            DriverShiftStatus.Pending.nameStatus
        }
    }

    fun getBgBorderStatus(context: Context): Drawable? = when (driverStatus) {
        DriverShiftStatus.Approved.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Approved.bg_border_status,
                null
            )
        }

        DriverShiftStatus.Reject.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Reject.bg_border_status,
                null
            )
        }
        DriverShiftStatus.Pending.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Pending.bg_border_status,
                null
            )
        }
        DriverShiftStatus.Blocked.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Blocked.bg_border_status,
                null
            )
        }
        else -> {
            context.resources?.let {
                VectorDrawableCompat.create(
                    it,
                    DriverShiftStatus.Pending.bg_border_status,
                    null
                )
            }
        }
    }

    fun getBgTopStatus(context: Context): Drawable? = when (driverStatus) {
        DriverShiftStatus.Approved.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Approved.bg_top_status,
                null
            )
        }
        DriverShiftStatus.Reject.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Reject.bg_top_status,
                null
            )
        }
        DriverShiftStatus.Pending.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Pending.bg_top_status,
                null
            )
        }
        DriverShiftStatus.Blocked.type -> context.resources?.let {
            VectorDrawableCompat.create(
                it,
                DriverShiftStatus.Blocked.bg_top_status,
                null
            )
        }
        else -> {
            context.resources?.let {
                VectorDrawableCompat.create(
                    it,
                    DriverShiftStatus.Pending.bg_top_status,
                    null
                )
            }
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