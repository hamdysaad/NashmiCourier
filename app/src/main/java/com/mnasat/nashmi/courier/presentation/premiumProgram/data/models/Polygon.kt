package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

data class Polygon(
    val geometry: Geometry? = null,
    val properties: Properties? = null,
    val type: String = ""
)

data class Geometry(
    val coordinates: List<List<List<Double>>>? = emptyList(),
    val type: String = ""
)

class Properties