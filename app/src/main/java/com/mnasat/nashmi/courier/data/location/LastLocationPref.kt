package com.mnasat.nashmi.courier.data.location

import android.content.Context
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.shgardi.shgardimap.ShgardiMapLatLng
import com.shgardi.basecore.data.BasePreferenceStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LastLocationPref @Inject constructor(@ApplicationContext context: Context) :
    BasePreferenceStorage(context) {


    private val lastLocationLat: String = "last_location_lat"
    private val lastLocationLng: String = "last_location_long"

    fun saveLastLocation(shgardiLatLng: ShgardiLatLng?) {
        shgardiLatLng ?: return
        putString(lastLocationLat, shgardiLatLng.latitude.toString())
        putString(lastLocationLng, shgardiLatLng.longitude.toString())
    }

    fun getLastLocation(): ShgardiMapLatLng? {
        val lat = getString(lastLocationLat, null)?.toDouble()
        val lng = getString(lastLocationLng, null)?.toDouble()
        lat ?: return null
        lng ?: return null
        return ShgardiMapLatLng(lat, lng)
    }
}