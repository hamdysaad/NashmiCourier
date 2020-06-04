package com.mnasat.nashmi.courier.model.availableClaimResponse

data class AvailableClaimsResponse(
        val message: String,
        val response: List<ClaimResponse>,
        val status: String
)