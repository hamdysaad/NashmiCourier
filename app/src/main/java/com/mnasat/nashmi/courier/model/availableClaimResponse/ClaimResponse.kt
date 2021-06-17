package com.mnasat.nashmi.courier.model.availableClaimResponse

data class ClaimResponse(
        val name: String,
        val id: String? = "",
        private val commission: Double? = 0.0,
        private val commissionVat: Double? = 0.0,
        private val finalCommission: Double? = 0.0,
        val isAvailable: Boolean
){


        fun getFinalCommission()  = finalCommission
}