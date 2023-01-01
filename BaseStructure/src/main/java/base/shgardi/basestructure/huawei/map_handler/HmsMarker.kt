package base.shgardi.basestructure.huawei.map_handler

import com.huawei.hms.maps.model.Marker


class HmsMarker(val marker: Marker?) : IShgardiMarker {


    override var position: ShgardiLatLng? = null
        get() = field
        set(value) {
            field = value
            marker?.position = field?.toHmsLatLng()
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