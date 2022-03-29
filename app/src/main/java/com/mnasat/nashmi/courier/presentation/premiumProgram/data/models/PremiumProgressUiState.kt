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
    var currentRunningDay: Int? = 5
    var guaranteeDays: Int? = 5
    var percentageAcceptedOrder: Double? = 40.0

    fun getPercentageString() = percentageAcceptedOrder?.toInt().toString().plus("%")

    fun calcPercentage() = percentageAcceptedOrder?.toInt()

    fun getTotalOrdersString() = "/".plus(totalOrders)

    fun getNumberOfDays()= "${currentRunningDay}/${guaranteeDays}"

    fun getAcceptOrder()= "${acceptedOrders}/${totalOrders}"

    fun getAcceptedOrdersString() = acceptedOrders.toString()

    fun getZoneString() = city?.getLocalizedName()?.plus(", ").plus(zone?.getLocalizedName())

    fun showTimeFromTO() =
        "$timeFrom - $timeTo"

    fun getTimeFrom24Format() = DateUtils.convertTo24Format(timeFrom)

    fun getTimeTo24Format() = DateUtils.convertTo24Format(timeTo)

}