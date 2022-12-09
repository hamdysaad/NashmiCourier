package com.mnasat.nashmi.courier.presentation.utiles

import android.location.Location
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.google.android.gms.maps.model.LatLng
import com.shgardi.shgardimap.ShgardiMapLatLng


fun isLatLngEmptyOrNull(latLng: LatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}

fun isShgardiLatLngEmpty(latLng: ShgardiMapLatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}

fun Location.ShgardiMapLatLng(): ShgardiMapLatLng {
    return ShgardiMapLatLng(this.latitude, this.longitude)
}



fun Location.toShgardiLatLng(): ShgardiLatLng {
    return ShgardiLatLng(this.latitude, this.longitude)
}

