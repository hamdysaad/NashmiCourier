package com.mnasat.nashmi.repo.remote.retrofit.dto.polygons

import com.google.gson.annotations.SerializedName

data class PolygonsResponse(
        @SerializedName("status") val status: String,
        @SerializedName("message") val message: String,
        @SerializedName("response") val response: Response?
)

data class Response(
        @SerializedName("geometries") val geometries: List<Geometries>
)

data class Geometries(
        @SerializedName("type") val type: String,
        @SerializedName("coordinates") val coordinates: List<List<List<Double>>>
)

