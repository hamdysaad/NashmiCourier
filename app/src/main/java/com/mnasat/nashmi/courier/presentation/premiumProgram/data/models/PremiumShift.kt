package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

data class PremiumShift(
    val driverStatus: Int,
    val id: Int,
    val pologon: String,
    val rejectDescription: String,
    val rejectName: Name,
    val timeFrom: String,
    val timeTo: String
)