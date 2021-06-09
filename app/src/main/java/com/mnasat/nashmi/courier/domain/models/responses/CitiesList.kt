package com.mnasat.nashmi.courier.domain.models.responses


class CitiesList(
    var cities: List<City>? = listOf(),
    var id: Int? = 0,
    var name: String? = ""
)