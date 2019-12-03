package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import android.app.Activity
import com.google.android.gms.location.LocationServices
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@SuppressLint("MissingPermission")
suspend fun getLastLocation(activity: Activity): String? {
    checkLocationPermissions(activity = activity)
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity)
    return suspendCoroutine { continuation ->
        fusedLocationClient.lastLocation
                .addOnFailureListener { continuation.resume(it.message) }
                .addOnSuccessListener { location ->
                    if (location == null)
                        continuation.resume(null)
                    else
                        continuation.resume(location.latitude.toString().plus(",").plus(location.longitude.toString()))
                }
    }
}