package com.mnasat.nashmi.courier.domain.models.responses

data class ClaimResponse(
        val name: String,
        val id: String? = "",
        val commission: Double? = 0.0,
        val commissionVat: Double? = 0.0,
        val isAvailable: Boolean
)