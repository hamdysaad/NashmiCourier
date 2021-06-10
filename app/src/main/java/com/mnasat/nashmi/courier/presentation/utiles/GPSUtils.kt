package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.provider.Settings
import com.google.android.gms.maps.model.LatLng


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


fun getDistance(lat1: Double, long1:Double,lat2 :Double,long2 :Double): Double {
    var distance = 0.0
    val locationA = Location("A")
    locationA.latitude = lat1
    locationA.longitude = long1
    val locationB = Location("B")
    locationB.latitude = lat2
    locationB.longitude = long2
    distance = locationA.distanceTo(locationB).toDouble()

    return distance
}


 fun getBearing(begin: LatLng, end: LatLng): Float {
    val lat = Math.abs(begin.latitude - end.latitude)
    val lng = Math.abs(begin.longitude - end.longitude)

    if (begin.latitude < end.latitude && begin.longitude < end.longitude)
        return Math.toDegrees(Math.atan(lng / lat)).toFloat()
    else if (begin.latitude >= end.latitude && begin.longitude < end.longitude)
        return (90 - Math.toDegrees(Math.atan(lng / lat)) + 90).toFloat()
    else if (begin.latitude >= end.latitude && begin.longitude >= end.longitude)
        return (Math.toDegrees(Math.atan(lng / lat)) + 180).toFloat()
    else if (begin.latitude < end.latitude && begin.longitude >= end.longitude)
        return (90 - Math.toDegrees(Math.atan(lng / lat)) + 270).toFloat()
    return -1f
}