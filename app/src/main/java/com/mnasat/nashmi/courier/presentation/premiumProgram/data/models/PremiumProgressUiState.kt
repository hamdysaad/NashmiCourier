package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class PremiumProgressUiState {
    var city: Name? = Name()
    var governorate: Name? = Name()
    var zone: Name? = Name()
    var timeFrom: String? = "05:00"
    var timeTo: String? = "18:00"
    var shfitHour: Int? = 3
    var totalOrders: Int? = 10
    var acceptedOrders: Int? = 4
    var percentageAcceptedOrder: Int? = 40

    fun getPercentageString() = percentageAcceptedOrder.toString().plus("%")

    fun getTotalOrdersString() = "/".plus(totalOrders)

    fun getAcceptedOrdersString() = acceptedOrders.toString()

    fun getZoneString() = city?.getLocalizedName()?.plus(", ").plus(zone?.getLocalizedName())

    fun showTimeFromTO() =
        timeFrom.plus(" - ").plus(timeTo)
}