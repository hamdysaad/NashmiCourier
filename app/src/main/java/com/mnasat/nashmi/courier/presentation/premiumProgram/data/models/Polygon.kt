package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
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

    fun getStrokeColor(inPolygon: Boolean, context: Context): Int {
        val color = if (inPolygon) R.color.shamrock else R.color.coral_red
        return ContextCompat.getColor(context, color)
    }

    fun getFillColor(inPolygon: Boolean, context: Context): Int {
        val color = if (inPolygon) R.color.shamrock_light else R.color.light_coral
        return ContextCompat.getColor(context, color)
    }
}

data class Geometry(
    val coordinates: List<List<List<Double>>>? = emptyList(),
    val type: String = ""
)

class Properties