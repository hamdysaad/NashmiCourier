package com.mnasat.nashmi.courier.model.currency

data class AvailableCurrenciesResponse(
        val message: String,
        val response: List<CurrenciesResponse>?,
        val status: String
)