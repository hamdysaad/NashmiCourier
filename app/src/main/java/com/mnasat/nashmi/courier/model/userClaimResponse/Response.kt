package com.mnasat.nashmi.courier.model.userClaimResponse

data class Response(
    val status: Int,
    val title: String,
    val traceId: String,
    val type: String
)