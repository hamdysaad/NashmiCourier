package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


class ApplyShiftBody : ArrayList<ApplyShiftBodyItem>()

data class ApplyShiftBodyItem(
    var timeFrom: String? = null,
    var timeTo: String? = null,
    var zoneId: Int? = null
)