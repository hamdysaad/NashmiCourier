package com.mnasat.nashmi.courier.data.location

import android.content.Context
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng

class LastLocationPref(context: Context) : BasePreferenceStorage(context) {


    private val lastLocationLat: String = "last_location_lat"
    private val lastLocationLng: String = "last_location_long"

    fun saveLastLocation(shgardiLatLng: ShgardiLatLng?) {
        shgardiLatLng ?: return
        putString(lastLocationLat , shgardiLatLng.latitude.toString())
        putString(lastLocationLng , shgardiLatLng.longitude.toString())
    }

    fun getLastLocation() : ShgardiLatLng?{
        val lat =  getString(lastLocationLat , null)?.toDouble()
        val lng =  getString(lastLocationLng , null)?.toDouble()
        lat ?: return null
        lng ?: return  null
        return ShgardiLatLng(lat , lng)
    }
}