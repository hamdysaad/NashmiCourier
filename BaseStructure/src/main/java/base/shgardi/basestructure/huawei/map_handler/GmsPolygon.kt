package base.shgardi.basestructure.huawei.map_handler

import androidx.core.content.ContextCompat
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.android.PolyUtil

class GmsPolygon : IShgardiPoly {

    override fun containsLocation(
        latLng: ShgardiLatLng,
        value: List<ShgardiLatLng>,
        b: Boolean
    ): Boolean {
        return PolyUtil.containsLocation(
            latLng.toGmsLatLng(),
            value.toMutableList().toGmsLatLng(),
            false
        )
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

