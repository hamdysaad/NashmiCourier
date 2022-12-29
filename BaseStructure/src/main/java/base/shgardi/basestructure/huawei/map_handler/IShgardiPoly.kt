package base.shgardi.basestructure.huawei.map_handler

import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.polygons.PolygonsResponse.Geometries
import base.shgardi.basestructure.utils.PolygonUtils
import com.google.android.gms.maps.model.Polygon


interface IShgardiPoly {

    //fun drawPolygonsGeometryMap(map: IShgardiMap, geometries: List<Geometries>?): MutableMap<String, List<ShgardiLatLng>>
    //fun saveGeometries(geometries: List<Geometries>)
    fun containsLocation(latLng: ShgardiLatLng, value: List<ShgardiLatLng>, b: Boolean): Boolean

    fun drawPolygonsGeometryMap(
        map: IShgardiMap,
        geometries: List<Geometries>?
    ): MutableMap<String, List<ShgardiLatLng>> {
        val areas = mutableMapOf<String, List<ShgardiLatLng>>()

        geometries?.forEachIndexed { index, geometrie ->
            val area = mutableListOf<ShgardiLatLng>()

            geometrie.coordinates.forEach { list ->
                list.forEach { latLng ->
                    val point = ShgardiLatLng(latLng[0], latLng[1])
                    area.add(point)
                }
            }
            drawPolyLine(map, area)
            areas[geometrie.id.toString()] = area
        }
        PolygonUtils.areas = areas
        return areas
    }

    fun drawPolyLine(
        map: IShgardiMap, area: List<ShgardiLatLng>,
        color: Int = R.color.yellow_orange,
        width: Float = 4f
    ): Any? {
        try {
            return map.addPolyline(area, color, width)

        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun drawPolygon(
        map: IShgardiMap, area: List<ShgardiLatLng>,
        strokeColor: Int = R.color.yellow_orange,
        fillColor: Int = R.color.yellow_orange,
        strokeWidth: Float = 4f
    ): Any? {
        try {

            return map.addPolygon(area, strokeColor, fillColor, strokeWidth)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun saveGeometries(geometries: List<Geometries>) {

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

    fun clearPolygon(polygon: Any?) {
        if (polygon is Polygon)
            return polygon.remove()
        if (polygon is com.huawei.hms.maps.model.Polygon)
            return polygon.remove()
    }


}