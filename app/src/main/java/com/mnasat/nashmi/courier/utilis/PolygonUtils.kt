package com.mnasat.nashmi.courier.utilis

import androidx.core.content.ContextCompat
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.android.PolyUtil
import com.google.maps.android.data.geojson.GeoJsonFeature
import com.google.maps.android.data.geojson.GeoJsonLayer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.repo.remote.retrofit.dto.polygons.Geometries
import java.util.*

object PolygonUtils {
    var areas = mutableMapOf<String, List<LatLng>>()
    var destinationAreaName: String = ""
    var polygonArea: List<LatLng> = mutableListOf()
    var geometries: List<Geometries> = mutableListOf()

    fun saveGeometricPolygon(geometries: List<Geometries>) {
        this.geometries = geometries
    }

    fun containsLocation(geoJsonLayer: GeoJsonLayer, point: LatLng): Boolean {
        var result = false
        val feature = getGeoJsonFeature(geoJsonLayer)
        if (feature != null) {
            val coordinates = getListFromGeoJson(geoJsonLayer)
            if (coordinates.isNotEmpty()) {
                result = PolyUtil.containsLocation(point, coordinates, false)
            }
        }
        return result
    }


    fun getListFromGeoJson(geoJsonLayer: GeoJsonLayer): List<LatLng> {

        val iterator = geoJsonLayer.features.iterator()
        if (iterator.hasNext()) { //sei que os ficheiros tem apenas uma feature!
            val s = iterator.next().geometry.geometryObject as List<List<LatLng>>
            if (s.isNotEmpty()) {
                return s[0]

            }
        }
        return ArrayList()
    }


    private fun getGeoJsonFeature(geoJsonLayer: GeoJsonLayer): GeoJsonFeature? {
        val iterator = geoJsonLayer.features.iterator()
        return if (iterator.hasNext()) { //sei que os ficheiros tem apenas uma feature!
            iterator.next()
        } else null
    }


    fun getLatLngsFromPolygonsGeometry(geometries: List<Geometries>): MutableList<LatLng> {
        val latLngs = mutableListOf<LatLng>()
        geometries.forEach { geometrie ->
            geometrie.coordinates.forEach { list ->
                list.forEach { latLng ->
                    val point = LatLng(latLng[0], latLng[1])
                    latLngs.add(point)
                }
            }
        }
        return latLngs
    }

    fun drawPolygonsGeometry(map: GoogleMap, geometries: List<Geometries>): MutableList<LatLng> {
        val allLatLngs = mutableListOf<LatLng>()
        geometries.forEach { geometrie ->
            val latLngs = mutableListOf<LatLng>()
            geometrie.coordinates.forEach { list ->
                list.forEach { latLng ->
                    val point = LatLng(latLng[0], latLng[1])
                    latLngs.add(point)
                    allLatLngs.add(point)
                }
            }

            try {
                map.addPolyline(PolylineOptions()
                        .addAll(latLngs)
                        .width(3f)
                        .color(ContextCompat.getColor(NashmiApplication.instance!!.applicationContext, R.color.yellow_orange)))
            } catch (e: java.lang.Exception) {
            } finally {
                latLngs.clear()
            }
        }
        return allLatLngs
    }

    fun drawPolygonsGeometryMap(map: GoogleMap?, geometries: List<Geometries>): MutableMap<String, List<LatLng>> {
        val areas = mutableMapOf<String, List<LatLng>>()

        geometries.forEachIndexed { index, geometrie ->
            val area = mutableListOf<LatLng>()

            geometrie.coordinates.forEach { list ->
                list.forEach { latLng ->
                    val point = LatLng(latLng[0], latLng[1])
                    area.add(point)
                }
            }

            try {
                map?.addPolyline(PolylineOptions()
                        .addAll(area)
                        .width(4f)
                        .color(ContextCompat.getColor(NashmiApplication.instance!!.applicationContext, R.color.yellow_orange)))
            } catch (e: java.lang.Exception) {
            } finally {

            }
            areas[geometrie.type.plus(index)] = area
        }
        PolygonUtils.areas = areas
        return areas
    }

    fun getAreaOfPoint(latLng: LatLng, areas: Map<String, List<LatLng>>): String {
        areas.forEach {
            if (PolyUtil.containsLocation(latLng, it.value, false)) {
                destinationAreaName = it.key
                polygonArea = it.value
                return it.key
            }
        }
        return ""
    }

    fun inPolygonArea(lat: Double, lng: Double): Boolean {
        val latLng = LatLng(lat, lng)
        return PolyUtil.containsLocation(latLng, polygonArea, false)
    }

    fun inPolygonAreas(lat: Double, lng: Double): Boolean {
        val latLng = LatLng(lat, lng)
        areas.forEach {
            if (PolyUtil.containsLocation(latLng, it.value, false)) {
                return true
            }
        }
        return false
    }


}