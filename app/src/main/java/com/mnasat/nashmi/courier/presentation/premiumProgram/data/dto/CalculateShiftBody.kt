package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


class CalculateShiftBody {
    var calculateShiftPriceList: List<CalculateShiftBodyItem>? = null
}

data class CalculateShiftBodyItem(
    var timeFrom: String? = null,
    var timeTo: String? = null,
    var zoneId: Int? = null
)