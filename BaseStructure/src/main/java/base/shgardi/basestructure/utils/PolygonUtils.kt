package base.shgardi.basestructure.utils

import android.content.Context
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data.polygons.PolygonsResponse.Geometries
import base.shgardi.basestructure.huawei.map_handler.IShgardiMap
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import timber.log.Timber

object PolygonUtils {
    var areas = mutableMapOf<String, List<ShgardiLatLng>>()
    var polygonId: String = ""
    var areaOfWorkId: Int = 0
    var polygonArea: List<ShgardiLatLng> = mutableListOf()
    var geometries: List<Geometries> = mutableListOf()


    /*fun containsLocation(geoJsonLayer: GeoJsonLayer, point: LatLng): Boolean {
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


    private fun getListFromGeoJson(geoJsonLayer: GeoJsonLayer): List<LatLng> {

        val iterator = geoJsonLayer.features.iterator()
        if (iterator.hasNext()) { //sei que os ficheiros tem apenas uma feature!
            val s = iterator.next().geometry.geometryObject as List<List<LatLng>>
            if (s.isNotEmpty()) {
                return s[0]

            }
        }
        return ArrayList()
    }
*/

/*    private fun getGeoJsonFeature(geoJsonLayer: GeoJsonLayer): GeoJsonFeature? {
        val iterator = geoJsonLayer.features.iterator()
        return if (iterator.hasNext()) { //sei que os ficheiros tem apenas uma feature!
            iterator.next()
        } else null
    }*/

/*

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
*/

    /* fun drawPolygonsGeometry(map: GoogleMap, geometries: List<Geometries>): MutableList<LatLng> {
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
                         .color(ContextCompat.getColor(NashmiApp.context, R.color.yellow_orange)))
             } catch (e: java.lang.Exception) {
             } finally {
                 latLngs.clear()
             }
         }
         return allLatLngs
     }*/

    fun drawPolygonsGeometryMap(
        context: Context?,
        map: IShgardiMap,
        geometries: List<Geometries>? = this.geometries
    ): MutableMap<String, List<ShgardiLatLng>> {


        return PolygonFactory.getPolygonInstance(context).drawPolygonsGeometryMap(map, geometries)


    }

    fun saveGeometries(geometries: List<Geometries>) {


        this.geometries = geometries
        val areas = mutableMapOf<String, List<ShgardiLatLng>>()

        geometries.forEachIndexed { index, geometrie ->
            val area = mutableListOf<ShgardiLatLng>()

            geometrie.coordinates.forEach { list ->
                list.forEach { latLng ->
                    val point = ShgardiLatLng(latLng[0], latLng[1])
                    area.add(point)
                }
            }
            areas[geometrie.id.toString()] = area
        }
        PolygonUtils.areas = areas
    }


    fun getPolygonID(
        context: Context?,
        latLng: ShgardiLatLng,
        areas: Map<String, List<ShgardiLatLng>>
    ): String {
        areas.forEach {
            if (PolygonFactory.getPolygonInstance(context)
                    .containsLocation(latLng, it.value, false)
            ) {
                polygonId = it.key
                polygonArea = it.value
                return it.key
            }
        }
        return ""
    }

    fun getAreaOfWorkId(polygonId: Int): Int {
        geometries.forEach { geometric ->
            if (geometric.id == polygonId)
                areaOfWorkId = geometric.areaId
        }
        return areaOfWorkId
    }

    fun inPolygonArea(context: Context?, lat: Double, lng: Double): Boolean {
        val latLng = ShgardiLatLng(lat, lng)
        return PolygonFactory.getPolygonInstance(context)
            .containsLocation(latLng, polygonArea, false)
    }

    fun inPolygonAreas(context: Context?, lat: Double, lng: Double): Boolean {
        val latLng = ShgardiLatLng(lat, lng)
        Timber.d(areas.size.toString())
        areas.forEach {
            if (PolygonFactory.getPolygonInstance(context)
                    .containsLocation(latLng, it.value, false)
            ) {
                return true
            }
        }
        return false
    }

    fun inSupportedArea(context: Context?): Boolean {
        val latLngStr = ProfilePref(context).getUserInfo().CurrentLatLng ?: ""
        return inPolygonAreas(
            context,
            latLngStr.split(",")[0].toDouble(),
            latLngStr.split(",")[1].toDouble()
        )

    }


}