package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.mnasat.nashmi.courier.R
import com.shgardi.polygons.Geometries

data class Polygon(
    val geometry: Geometries? = null,
    val properties: Properties? = null,
    val type: String = ""
) {
    fun getPoints(): List<ShgardiMapLatLng> {
        return geometry?.coordinates?.map { it.map { point -> ShgardiMapLatLng(point[1], point[0]) } }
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

    fun getGeometries(): List<Geometries> {
        return geometry?.let { listOf(it) } ?: emptyList()
    }

    companion object{

        //Create reversed
        fun createForTalqa(polygons: List<List<Double>>): Polygon{
            return Polygon(
                geometry = Geometries(
                    coordinates = listOf(polygons.map { it.reversed() })
                )
            )
        }
    }
}


class Properties