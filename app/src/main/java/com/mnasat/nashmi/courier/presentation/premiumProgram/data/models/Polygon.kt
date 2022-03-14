package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng

data class Polygon(
    val geometry: Geometry? = null,
    val properties: Properties? = null,
    val type: String = ""
) {
    fun getPoints(): List<ShgardiLatLng> {
        return geometry?.coordinates?.map { it.map { point -> ShgardiLatLng(point[1], point[0]) } }
            ?.firstOrNull() ?: emptyList()
    }
}

data class Geometry(
    val coordinates: List<List<List<Double>>>? = emptyList(),
    val type: String = ""
)

class Properties