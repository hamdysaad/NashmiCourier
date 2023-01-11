package base.shgardi.basestructure.huawei.map_handler

import com.huawei.hms.maps.SupportMapFragment

class HmsMapFragment : SupportMapFragment(), IShgardiMapSupportFragment {

    override fun getShgardiMapAsync(onMapReadyCallback: ShgardiOnMapReadyCallback) {

        getMapAsync { p0 -> onMapReadyCallback.onMapReady(HmsMap(p0)) }
    }




}