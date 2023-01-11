package base.shgardi.basestructure.huawei.map_handler

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.BitmapDescriptorFactory as GmsBitmapDescriptorFactory
import com.google.android.gms.maps.model.MarkerOptions as GmsMarkerOption
import com.huawei.hms.maps.model.BitmapDescriptorFactory as HmsBitmapDescriptorFactory
import com.huawei.hms.maps.model.MarkerOptions as HmsMarkerOption

class ShgardiMarketOption {


    private var iconRes: Int? = null
    private var titleString: String? = null
    private var latLng: ShgardiLatLng? = null
    private var context: Context? = null

    fun position(latLng: ShgardiLatLng): ShgardiMarketOption {

        this.latLng = latLng

        return this
    }


    fun title(titleString: String?) {

        this.titleString = titleString

    }

    fun icon(iconRes: Int, context: Context) {
        this.iconRes = iconRes
        this.context = context
    }

    fun toGmsMarkerOption(): GmsMarkerOption {
        val markerOptions = GmsMarkerOption()
        latLng?.toGmsLatLng()?.let { markerOptions.position(it) }
        markerOptions.title(titleString)
        markerOptions.icon(iconRes?.let { GmsBitmapDescriptorFactory.fromResource(it) })

        return markerOptions
    }

    fun toHmsMarkerOption(): HmsMarkerOption? {
        val markerOptions = HmsMarkerOption()
        latLng?.toHmsLatLng()?.let { markerOptions.position(it) }
        markerOptions.title(titleString)
        markerOptions.icon(iconRes?.let {
            HmsBitmapDescriptorFactory.fromBitmap(
                (ContextCompat.getDrawable(
                    context!!,
                    it
                ) as? BitmapDrawable)?.bitmap
            )
        })

        return markerOptions
    }
}