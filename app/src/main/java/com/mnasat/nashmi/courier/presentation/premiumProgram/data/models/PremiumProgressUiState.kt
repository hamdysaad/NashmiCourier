package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class PremiumProgressUiState {
    var city: Name? = Name()
    var governorate: Name? = Name()
    var zone: Name? = Name()
    var timeFrom: String? = "05:00 PM"
    var timeTo: String? = "10:00 PM"
    var shfitHour: Int? = 10
    var totalOrders: Int? = 11
    var acceptedOrders: Int? = 5
    var currentRunningDay: Int? = 5
    var guaranteeDays: Int? = 5
    var percentageAcceptedOrder: Double? = 40.0
    var guaranteeAmount: Double? = 40.0
    var inZone: Boolean? = null

    fun getPercentageString() = percentageAcceptedOrder?.toInt().toString().plus("%")

    fun calcPercentage() = percentageAcceptedOrder?.toInt()

    fun getTotalOrdersString() = "/".plus(totalOrders)

    fun getNumberOfDays() = "${currentRunningDay}/${guaranteeDays}"

    fun getAcceptOrder() = "${acceptedOrders}/${totalOrders}"

    fun getAmountTxt(context: Context) =
        "$guaranteeAmount ${context.getString(R.string.currency_unit)}"

    fun getAcceptedOrdersString() = acceptedOrders.toString()

    fun getZoneString() = city?.getLocalizedName()?.plus(", ").plus(zone?.getLocalizedName())

    fun showTimeFromTO() =
        "$timeFrom - $timeTo"

    fun getTimeFrom24Format() = DateUtils.convertTo24Format(timeFrom)

    fun getTimeTo24Format() = DateUtils.convertTo24Format(timeTo)


    fun getHeaderBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                if (inZone == true) R.drawable.bg_sharmork_10 else R.drawable.bg_red_orange_10,
                null
            )
        }
    }

    fun getZoneStateText(context: Context): String {
        return context.getString(if (inZone == true) R.string.in_zone else R.string.warning_out_of_zone)
    }

    fun isShowHeader() = inZone != null
    fun isShowHeaderLoading() = inZone == null

}