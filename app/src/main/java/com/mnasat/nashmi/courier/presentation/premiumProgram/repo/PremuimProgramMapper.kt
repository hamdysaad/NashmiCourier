package com.mnasat.nashmi.courier.presentation.premiumProgram

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBodyItem

fun PremiumProgramState.toBody(): ApplyShiftBody {
    val shift = ApplyShiftBodyItem().apply {
        zoneId = zone?.id
        timeFrom = fromShift?.timeFrom
        timeTo = toShift?.timeTo
    }
    return ApplyShiftBody().apply { add(shift) }
}