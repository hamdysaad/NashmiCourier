package com.mnasat.nashmi.courier.ui.fragment.wallet

import com.mnasat.nashmi.courier.model.currency.CurrenciesResponse

data class AvailableClaimsResponse(
        val message: String,
        val response: List<ClaimResponse>,
        val status: String
)