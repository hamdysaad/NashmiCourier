package base.shgardi.basestructure.huawei.map_handler

import com.google.android.gms.maps.model.Marker

class GmsMarker(val marker: Marker?) : IShgardiMarker {


    override var position: ShgardiLatLng? = null
        get() = field
        set(value) {
            field = value
            marker?.position = field?.toGmsLatLng()!!
        }
    override var isVisible: Boolean? = null
        get() = field
        set(value) {
            field = value
            marker?.isVisible = field ?: true
        }

    override fun remove() {
       marker?.remove()
    }

}