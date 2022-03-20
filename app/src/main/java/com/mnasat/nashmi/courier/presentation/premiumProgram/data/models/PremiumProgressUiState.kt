package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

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
    var percentageAcceptedOrder: Int? = 40

    fun getPercentageString() = if (totalOrders == 0) "0%"
    else totalOrders?.let { (acceptedOrders?.times(100))?.div(it) }.toString().plus("%")

    fun calcPercentage() = if (totalOrders == 0) 0
    else totalOrders?.let { (acceptedOrders?.times(100))?.div(it) }

    fun getTotalOrdersString() = "/".plus(totalOrders)

    fun getAcceptedOrdersString() = acceptedOrders.toString()

    fun getZoneString() = city?.getLocalizedName()?.plus(", ").plus(zone?.getLocalizedName())

    fun showTimeFromTO() =
        "$timeFrom - $timeTo"

    fun getTimeFromHourInt() = DateUtils.convert12HTo24(timeFrom).let {
        it.substring(0, it.indexOf(":")).toInt()
    }

    fun getTimeToHourInt() = DateUtils.convert12HTo24(timeTo).let {
        it.substring(0, it.indexOf(":")).toInt()
    }
}