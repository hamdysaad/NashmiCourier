package com.mnasat.nashmi.courier.domain.models.responses

data class ChangePhoneResponse(
    val message: String,
    val changePhone: ChangePhone,
    val status: String
)