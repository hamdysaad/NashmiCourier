package com.mnasat.nashmi.courier.presentation.premiumProgram.repo

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ApplyShiftBodyItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.CalculateShiftBody
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.CalculateShiftBodyItem
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgramState
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumProgressUiState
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
    uiState.amount = this.amount
    uiState.city = this.city
    uiState.zone = this.zone
    uiState.governorate = this.governorate
    uiState.createdAt = this.createdAt
    uiState.startDate = this.startDate
    uiState.endDate = this.endDate
    uiState.mapImage = this.mapImage
    uiState.numberOfDay = this.numberOfDay
    uiState.codeDriverShift = this.codeDriverShift
    return uiState
}

fun RunningShift.toPremiumProgressUiState(): PremiumProgressUiState {
    val uiState = PremiumProgressUiState()
    uiState.timeFrom = timeFrom
    uiState.timeTo = timeTo
    uiState.timeDateFrom = timeDateFrom
    uiState.timeDateTo = timeDateTo
    uiState.city = city
    uiState.governorate = governorate
    uiState.zone = zone
    uiState.totalOrders = totalOrder
    uiState.acceptedOrders = totalAcceptedOrder
    uiState.currentRunningDay = currentRunningDay
    uiState.guaranteeDays = guaranteeDays
    uiState.shfitHour = shfitHour
    uiState.percentageAcceptedOrder = percentageAcceptedOrder
    uiState.guaranteeAmount = guaranteeAmount
    return uiState
}

//Returns time converted from 25 hour to time with AM and PM
//Params : "15:00"
//Returns : "03:00 PM"
fun String.to12Hour(): String {
    split(":").let {
        val hour = it.first().toIntOrNull()
        val minutes = it.last()

        return when (hour) {
            0 -> "12:${minutes} AM"
            in 1..11 -> "$this AM"
            12 -> "${hour}:${minutes} PM"
            in 13..23 -> "${hour?.minus(12)}:${minutes} PM"
            else -> ""
        }
    }
}