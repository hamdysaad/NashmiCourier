package com.mnasat.nashmi.courier.presentation.premiumProgram

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBodyItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.CalculateShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.CalculateShiftBodyItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState

fun PremiumProgramState.toCalculateBody(): CalculateShiftBody {
    val shift = CalculateShiftBodyItem().apply {
        zoneId = zone?.id
        timeFrom = fromShift?.timeFrom
        timeTo = toShift?.timeTo
    }
    return CalculateShiftBody().apply {
        calculateShiftPriceList = listOf(shift)
    }
}

fun PremiumProgramState.toApplyBody(): ApplyShiftBody {
    val shift = ApplyShiftBodyItem().apply {
        zoneId = zone?.id
        timeFrom = fromShift?.timeFrom
        timeTo = toShift?.timeTo
    }
    return ApplyShiftBody().apply {
        driverSelectShiftsList = listOf(shift)
    }
}

fun PremiumShift.toUIState(): PremiumShiftUIState {
    val uiState = PremiumShiftUIState()
    uiState.driverStatus = this.driverStatus
    uiState.id = this.id
    uiState.polygon = this.polygon
    uiState.rejectDescription = this.rejectDescription
    uiState.rejectName = this.rejectName
    uiState.timeFrom = this.timeFrom
    uiState.timeTo = this.timeTo
    uiState.amount = amount
    uiState.city = city
    uiState.zone = zone
    uiState.governorate = governorate
    uiState.createdAt = createdAt
    return uiState
}