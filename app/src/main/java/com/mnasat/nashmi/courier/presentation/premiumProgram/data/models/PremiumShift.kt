package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

data class PremiumShift(
    val driverStatus: Int?,
    val id: Int?,
    val numberOfDay: Int?,
    val polygon: Polygon? = null,
    val rejectDescription: String?,
    val rejectName: Name?,
    val city: Name?,
    val zone: Name?,
    val governorate: Name?,
    val timeFrom: String?,
    val timeTo: String?,
    val amount: Double?,
    val createdAt: String?,
    val startDate: String?,
    val endDate: String?,
    val mapImage: String?,
    val codeDriverShift: String?
)