package com.mnasat.nashmi.courier.presentation.utiles

import android.location.Location
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.google.android.gms.maps.model.LatLng


fun isLatLngEmptyOrNull(latLng: LatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}

fun isShgardiLatLngEmpty(latLng: ShgardiLatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}
fun Location.toShgardiLatLng(): ShgardiLatLng {
    return ShgardiLatLng(this.latitude, this.longitude)
}

