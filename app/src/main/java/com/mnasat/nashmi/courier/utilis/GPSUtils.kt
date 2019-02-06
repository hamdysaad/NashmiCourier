package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.provider.Settings


fun isLocationServiceEnabled(context: Context): Boolean {
    var locationManager: LocationManager? = null
    var gpsEnabled = false
    var networkEnabled = false

    if (locationManager == null)
        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager?
    try {
        gpsEnabled = locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)
    } catch (ex: Exception) {
        //do nothing...
    }

    try {
        networkEnabled = locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    } catch (ex: Exception) {
        //do nothing...
    }

    return gpsEnabled || networkEnabled

}

fun enableGPS(context: Context) {
    val myIntent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    myIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(myIntent)
}