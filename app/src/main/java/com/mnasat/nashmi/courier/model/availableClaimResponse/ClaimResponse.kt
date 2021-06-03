package com.mnasat.nashmi.courier.model.availableClaimResponse

data class ClaimResponse(
        val name: String,
        val id: String? = "",
        val commission: Double? = 0.0,
        val commissionVat: Double? = 0.0,
        val isAvailable: Boolean
)