package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import android.app.Activity
import android.arch.lifecycle.MutableLiveData
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Location
import android.support.v4.app.ActivityCompat
import android.widget.Toast
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.ui.activity.pickuplocation.PickUpLocationActivity

class LocationUtils {
    val currentLatLng = MutableLiveData<LatLng>()

    @SuppressLint("MissingPermission")
    fun getCurrentLatLng(activity: Activity) {
        if (!isLocationServiceEnabled(activity.applicationContext)) {
            Toast.makeText(activity, "please open GPS", Toast.LENGTH_SHORT).show()
            return
        }


        var locationRequest: LocationRequest
        var fusedLocationClient: FusedLocationProviderClient
        var locationCallback: LocationCallback
        var lastLocation: Location


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity)
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)

                lastLocation = p0.lastLocation
                val lat = lastLocation.latitude
                val lng = lastLocation.longitude
            }
        }

        locationRequest = LocationRequest()
        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(activity)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            if (ActivityCompat.checkSelfPermission(activity,
                            android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(activity,
                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                        PickUpLocationActivity.LOCATION_PERMISSION_REQUEST_CODE)
            }
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null /* Looper */)
        }



        fusedLocationClient.lastLocation.addOnSuccessListener {
            if (it == null) return@addOnSuccessListener
            currentLatLng.value = LatLng(it.latitude, it.longitude)
        }

    }


}