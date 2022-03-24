package com.mnasat.nashmi.courier.presentation.utiles

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.base.socket.recievers.BatteryReceiver

class LocationUtils {

    private lateinit var batteryReceiver: BatteryReceiver
    val currentLatLng = MutableLiveData<LatLng>()

    @SuppressLint("MissingPermission", "LongLogTag")
    fun getCurrentLatLng(activity: Activity) {
        val LOCATION_PERMISSION_REQUEST_CODE = 1
        if (!isLocationServiceEnabled(activity.applicationContext)) {
            Toast.makeText(activity, "please open GPS", Toast.LENGTH_SHORT).show()
            return
        }


        var locationRequest: LocationRequest = LocationRequest()
        var fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(activity)
        var locationCallback: LocationCallback
        var lastLocation: Location


        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)

                lastLocation = p0.lastLocation
                val lat = lastLocation.latitude
                val lng = lastLocation.longitude
            }
        }

        batteryReceiver = BatteryReceiver()

        val batteryLevel = BatteryReceiver.percentage.value

        when (batteryLevel) {
            in 90..100 -> {
                locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            }
            in 70..89 -> {
                locationRequest.priority = LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY
            }
            else -> {
                locationRequest.priority = LocationRequest.PRIORITY_LOW_POWER
            }
        }

        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000


        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(activity)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            if (ActivityCompat.checkSelfPermission(activity,
                            android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(activity,
                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                        LOCATION_PERMISSION_REQUEST_CODE)
            }
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        }



        fusedLocationClient.lastLocation.addOnSuccessListener {
            if (it == null) return@addOnSuccessListener
            currentLatLng.value = LatLng(it.latitude, it.longitude)
        }


    }


}

fun isLatLngEmptyOrNull(latLng: LatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}
fun isShgardiLatLngEmpty(latLng: ShgardiLatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}
fun Location.toShgardiLatLng(): ShgardiLatLng {
    return ShgardiLatLng(this.latitude, this.longitude)
}

