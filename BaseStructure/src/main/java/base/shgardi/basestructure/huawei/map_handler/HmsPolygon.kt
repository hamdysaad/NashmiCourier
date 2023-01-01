package base.shgardi.basestructure.huawei.map_handler

import com.huawei.hms.maps.model.Polygon


class HmsPolygon : IShgardiPoly {



    override fun containsLocation(latLng: ShgardiLatLng, value: List<ShgardiLatLng>, b: Boolean): Boolean {

        return  HuaweiPolyUtil.containsLocation(latLng.toHmsLatLng() , value.toMutableList().toHmsLatLng() , false)

    }

    override fun drawPolygon(
        map: IShgardiMap,
        area: List<ShgardiLatLng>,
        strokeColor: Int,
        fillColor: Int,
        strokeWidth: Float
    ): Polygon? {
        return super.drawPolygon(map, area, strokeColor, fillColor, strokeWidth) as? Polygon?
    }
}

