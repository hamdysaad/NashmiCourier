package com.mnasat.nashmi.courier.presentation.premiumProgram

import com.mnasat.nashmi.courier.presentation.premiumProgram.apply.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.ApplyShiftBodyItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.ApplyShiftResponse

fun PremiumProgramState.toBody(): ApplyShiftBody {
    val shift = ApplyShiftBodyItem().apply {
        zoneId = zone?.id
        timeFrom = fromShift?.timeFrom
        timeTo = toShift?.timeTo
    }
    return ApplyShiftBody().apply { add(shift) }
}