package com.mnasat.nashmi.courier.domain.models.responses

data class ClaimResponse(
        val name: String,
        val id: String? = "",
        private val commission: Double? = 0.0,
        private val commissionVat: Double? = 0.0,
        private val finalCommission: Double? = 0.0,
        private val maxAmountAllowed: Double? = 0.0,
        private val minAmountAllowed: Double? = 0.0,
        val isAvailable: Boolean
){
        fun getFinalCommission()  = finalCommission
        fun getMinTransaction()  = minAmountAllowed
        fun getMaxTransaction()  = maxAmountAllowed
}