package com.mnasat.nashmi.courier.domain.models.responses

data class UserClaimResponse(
    val status: Int,
    val title: String,
    val traceId: String,
    val type: String
)