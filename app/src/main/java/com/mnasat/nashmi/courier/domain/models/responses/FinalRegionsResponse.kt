package com.mnasat.nashmi.courier.domain.models.responses


class FinalRegionsResponse(
    var message: String? = "",
    var response: List<CitiesList>? = listOf(),
    var status: String? = ""
)