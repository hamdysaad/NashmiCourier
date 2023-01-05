package com.mnasat.nashmi.courier.presentation.utiles

import android.location.Location
import com.google.android.gms.maps.model.LatLng
import com.shgardi.shgardimap.ShgardiMapLatLng


fun isLatLngEmptyOrNull(latLng: LatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}

fun isShgardiLatLngEmpty(latLng: ShgardiMapLatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}

fun Location.toShgardiLatLng(): ShgardiMapLatLng {
    return ShgardiMapLatLng(this.latitude, this.longitude)
}

