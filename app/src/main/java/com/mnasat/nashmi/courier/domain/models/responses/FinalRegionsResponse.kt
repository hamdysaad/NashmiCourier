package com.mnasat.nashmi.courier.domain.models.responses


class FinalRegionsResponse(
    var message: String? = "",
    var citiesList: List<CitiesList>? = listOf(),
    var status: String? = ""
)