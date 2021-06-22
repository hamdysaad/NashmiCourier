package com.mnasat.nashmi.courier.domain.models.responses

data class GetUserClaimResponse(
    val message: String,
    val response: UserClaimResponse?,
    val status: String
)