package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.Color
import android.os.Build
import androidx.annotation.RequiresApi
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

    fun getStrokeColor(currentLatLng: ShgardiLatLng?, context: Context): Int {
        currentLatLng ?: return Color.RED
        val inPolygon = PolygonFactory.getPolygonInstance(context)
            .containsLocation(currentLatLng, getPoints(), false)
        return if (inPolygon) Color.GREEN else Color.RED
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getFillColor(currentLatLng: ShgardiLatLng?, context: Context): Int {
        currentLatLng ?: return Color.parseColor("#3C006C32")
        val inPolygon = PolygonFactory.getPolygonInstance(context)
            .containsLocation(currentLatLng, getPoints(), false)
        return if (inPolygon) Color.parseColor("#3C006C32")
        else Color.parseColor("#23D90000")
    }
}

data class Geometry(
    val coordinates: List<List<List<Double>>>? = emptyList(),
    val type: String = ""
)

class Properties