package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import android.app.Activity
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.app.ActivityCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*

class FusedLocationUtils(activity: Activity) {
    private var fusedLocationProviderClient: FusedLocationProviderClient? = null
    var location = MutableLiveData<Location>()
    private lateinit var activity: Activity
    private lateinit var locationRequest: LocationRequest


    init {
        getInstance(activity)
    }

    // using singleton pattern to get the locationProviderClient
    fun getInstance(appContext: Activity): FusedLocationProviderClient {
        activity = appContext
        location = MutableLiveData()
        if (fusedLocationProviderClient == null)
            fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(appContext)
        return fusedLocationProviderClient!!
    }

    @SuppressLint("MissingPermission")
    fun getLastLocation(): LiveData<Location> {
        fusedLocationProviderClient!!.lastLocation
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null)
                        location.postValue(loc)
                }

        return location
    }

    @SuppressLint("MissingPermission")
    fun getLocation(): LiveData<Location> {
        val locationRequest = LocationRequest()
        locationRequest.interval = 10
        locationRequest.fastestInterval = 50
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        fusedLocationProviderClient!!.requestLocationUpdates(locationRequest, object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                location.value = p0.locations[0]
                fusedLocationProviderClient!!.removeLocationUpdates(this)
            }
        }, null)
        return location
    }



    fun requestLocationUpdates(): LiveData<Location>? {
        if (ActivityCompat.checkSelfPermission(activity,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                    REQUEST_PERMISSION_CODE)
            return null
        }

        locationRequest = LocationRequest()
        locationRequest.interval = 10
        locationRequest.fastestInterval = 50
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(activity)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            fusedLocationProviderClient!!.requestLocationUpdates(locationRequest, object : LocationCallback() {
                override fun onLocationResult(p0: LocationResult) {
                    super.onLocationResult(p0)
                    location.value = p0.locations[0]
                    fusedLocationProviderClient!!.removeLocationUpdates(this)
                }
            }, null /* Looper */)
        }

        task.addOnFailureListener { e ->
            // 6
            if (e is ResolvableApiException) {
                // Location settings are not satisfied, but this can be fixed
                // by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    e.startResolutionForResult(activity,
                            2)
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                }
            }
        }


        return location
    }

}