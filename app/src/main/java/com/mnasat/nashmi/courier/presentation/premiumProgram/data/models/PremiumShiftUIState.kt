package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import base.shgardi.basestructure.image_url.imageLogisticsUrl
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

open class PremiumShiftUIState {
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
    var amount: Double? = 100.0
    var createdAt: String? = "2022-03-15T14:45:50.014Z"
    var mapImage: String? = ""
    var startDate: String? = ""
    var endDate: String? = ""
    var codeDriverShift: String? = ""
    var days: Int? = 0
    var numberOfDay: Int? = 0

    fun getIdString(): String {
        if (codeDriverShift == null)
            return ""
        return "#".plus(codeDriverShift)
    }

    fun getIdString2(context: Context): String {
        if (codeDriverShift.isNullOrEmpty())
            return context.getString(R.string.shift)
        return context.getString(R.string.shift).plus(" #").plus(codeDriverShift)
    }

    fun getDaysString(context: Context) =
        numberOfDay.toString().plus(context.getString(R.string._d))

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
        if (mapImage.isNullOrEmpty())
            mapImage =
                "ZoneMapImage/e9ec88b5-dc24-4303-9e0b-8b4de65da79a_2022-03-16_04-23-48-PM.jpg"
        return imageLogisticsUrl.plus(mapImage)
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

    fun isShowDate(): Boolean =
        when (driverStatus) {
            DriverShiftStatus.Approved.type, DriverShiftStatus.Completed.type -> true
            else -> false
        }

    fun isShiftAccepted(): Boolean =
        when (driverStatus) {
            DriverShiftStatus.Approved.type -> true
            else -> false
        }

    fun isRejectedMessage(): Boolean =
        when (driverStatus) {
            DriverShiftStatus.Reject.type, DriverShiftStatus.Blocked.type -> true
            else -> false
        }

    @RequiresApi(Build.VERSION_CODES.N)
    fun getCreatedDate(context: Context): String {
        var result = ""
        val day = createdAt?.let { DateUtils.convertDateToDay(it) }
        val month = createdAt?.let { DateUtils.convertDateToMonthNum(it) }
        val year = createdAt?.let { DateUtils.convertDateToYear(it) }
        result =
            context.getString(R.string.date_applying).plus("     $day").plus(".").plus(month)
                .plus(".").plus(year)
        return result
    }

    @RequiresApi(Build.VERSION_CODES.N)
    open fun getDateName(date: String? = null): String {
        var result = ""
        val day = date?.let { DateUtils.convertDateToDay(it) }
        val month = date?.let { DateUtils.convertDateToMonth(it) }
        val year = date?.let { DateUtils.convertDateToYear(it) }
        result = day.plus(month).plus(",").plus(year)
        return result
    }

    fun getFrom(): String? = timeFrom?.let { DateUtils.convert24Hto12H(it) }

    fun getTimeTO(): String? = timeTo?.let { DateUtils.convert24Hto12H(it) }

    fun getTime(): String? = getFrom().plus(" - ").plus(getTimeTO())

    fun getAmountString(context: Context): String =
        amount.toString().plus(" ").plus(context.getString(R.string.currency_unit))

    fun getLocation(): String? =
        governorate?.getLocalizedName()?.plus(", ")?.plus(city?.getLocalizedName())?.plus(", ")
            ?.plus(zone?.getLocalizedName())
}