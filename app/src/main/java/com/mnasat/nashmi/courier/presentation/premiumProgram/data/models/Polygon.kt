package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.R

data class Polygon(
    val geometry: Geometry? = null,
    val properties: Properties? = null,
    val type: String = ""
) {
    fun getPoints(): List<ShgardiLatLng> {
        return geometry?.coordinates?.map { it.map { point -> ShgardiLatLng(point[1], point[0]) } }
            ?.firstOrNull() ?: emptyList()
    }

    fun getBorderColor(currentLatLng: ShgardiLatLng?, context: Context): Int {
        currentLatLng ?: return R.color.red_new
        val inPolygon = PolygonFactory.getPolygonInstance(context)
            .containsLocation(currentLatLng, getPoints(), false)
        return if (inPolygon) R.color.green else R.color.red_new
    }
}

data class Geometry(
    val coordinates: List<List<List<Double>>>? = emptyList(),
    val type: String = ""
)

class Properties