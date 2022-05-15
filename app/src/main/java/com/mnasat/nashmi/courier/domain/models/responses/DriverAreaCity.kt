package com.mnasat.nashmi.courier.domain.models.responses

data class DriverAreaCity(
        var area: String? = "",
        var city: String? = "",
        var driverId: String? = "",
        var cityId: Int? = null,
        var areaId: Int? = null,
)
