package base.shgardi.basestructure.huawei.map_handler


import com.google.android.gms.maps.SupportMapFragment

class GmsMapFragment : SupportMapFragment(), IShgardiMapSupportFragment {

    override fun getShgardiMapAsync(onMapReadyCallback: ShgardiOnMapReadyCallback) {

        getMapAsync { p0 -> onMapReadyCallback.onMapReady(GmsMap(p0)) }
    }


}