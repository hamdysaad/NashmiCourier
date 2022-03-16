package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageLogisticsUrl
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class PremiumShiftUIState {
    var driverStatus: Int? = 0
    var id: Int? = 0
    var polygon: Polygon? = null
    var rejectDescription: String? = "test"
    var rejectName: Name? = Name()
    var city: Name? = Name()
    var zone: Name? = Name()
    var governorate: Name? = Name()
    var timeFrom: String? = "13:00"
    var timeTo: String? = "18:00"
    var amount: Int? = 100
    var createdAt: String? = "2022-03-15T14:45:50.014Z"
    var mapImage: String? = ""

    fun getStatusName(): Int = when (driverStatus) {
        DriverShiftStatus.Approved.type -> DriverShiftStatus.Approved.nameStatus
        DriverShiftStatus.Reject.type -> DriverShiftStatus.Reject.nameStatus
        DriverShiftStatus.Pending.type -> DriverShiftStatus.Pending.nameStatus
        DriverShiftStatus.Blocked.type -> DriverShiftStatus.Blocked.nameStatus
        else -> {
            R.string.undefined
        }
    }

    fun getStaticMapImg(): String {
        return "https://dev.cdn.shgardi.app/logistics/ZoneMapImage/e9ec88b5-dc24-4303-9e0b-8b4de65da79a_2022-03-16_04-23-48-PM.jpg"
        //return "https://dev.cdn.shgardi.app/logistics/".plus(mapImage)
        //return imageLogisticsUrl.plus(mapImage)
    }

    fun getStaticMapVisibility() =
        if (driverStatus == DriverShiftStatus.Approved.type) View.VISIBLE else View.GONE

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

    @RequiresApi(Build.VERSION_CODES.N)
    fun getCreatedDate(): String {
        var result = ""
        val day = createdAt?.let { DateUtils.convertDateToDay(it) }
        val month = createdAt?.let { DateUtils.convertDateToMonthNum(it) }
        val year = createdAt?.let { DateUtils.convertDateToYear(it) }
        result = day.plus(".").plus(month).plus(".").plus(year)
        return result
    }

    fun getFrom(): String? = timeFrom?.let { DateUtils.convert24Hto12H(it) }
    fun getTimeTO(): String? = timeTo?.let { DateUtils.convert24Hto12H(it) }
}