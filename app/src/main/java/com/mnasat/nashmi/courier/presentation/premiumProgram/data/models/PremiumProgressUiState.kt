package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class PremiumProgressUiState {
    var city: Name = Name()
    var timeFrom = "05:00"
    var timeTo = "18:00"
    var totalOrders = 10
    var acceptedOrders = 5

    fun getPercentageString() = ((acceptedOrders * 100) / totalOrders).toString().plus("%")
    fun getPercentage() = (acceptedOrders * 100) / totalOrders

    fun getTotalOrdersString() = "/".plus(totalOrders)
    fun getAcceptedOrdersString() = acceptedOrders.toString()
    fun showTimeFromTO() =
        DateUtils.convert24Hto12H(timeFrom).plus(" - ").plus(DateUtils.convert24Hto12H(timeTo))

    fun getTimersHours() =
        (timeTo.let {
            it.substring(0, it.indexOf(":"))
        }.toInt() - timeFrom.let {
            it.substring(
                0,
                it.indexOf(":")
            )
        }.toInt()).toString()
}