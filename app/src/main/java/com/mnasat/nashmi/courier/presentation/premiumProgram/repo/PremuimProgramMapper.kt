package com.mnasat.nashmi.courier.presentation.premiumProgram

import com.mnasat.nashmi.courier.presentation.premiumProgram.model.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.ApplyShiftBodyItem

fun PremiumProgramState.toBody(): ApplyShiftBody {
    val shift = ApplyShiftBodyItem().apply {
        zoneId = zone?.id
        timeFrom = fromShift?.timeFrom
        timeTo = toShift?.timeTo
    }
    return ApplyShiftBody().apply { add(shift) }
}