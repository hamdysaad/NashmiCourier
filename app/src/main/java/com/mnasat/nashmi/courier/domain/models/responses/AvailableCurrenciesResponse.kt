package com.mnasat.nashmi.courier.domain.models.responses

data class AvailableCurrenciesResponse(
        val message: String,
        val response: List<CurrenciesResponse>?,
        val status: String
)