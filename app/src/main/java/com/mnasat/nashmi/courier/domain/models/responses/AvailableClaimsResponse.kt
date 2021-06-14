package com.mnasat.nashmi.courier.domain.models.responses

data class AvailableClaimsResponse(
        val message: String,
        val response: List<ClaimResponse>,
        val status: String
)