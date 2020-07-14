package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkLocationPermissions
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

const val TAG = "LocationUtil"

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

fun isMockSettingsON(context: Context): Boolean {
    // returns true if mock location enabled, false if not enabled.
    return if (Settings.Secure.getString(context.getContentResolver(),
                    Settings.Secure.ALLOW_MOCK_LOCATION).equals("0"))
        false
    else
        true
}

fun areThereMockPermissionApps(context: Context): Boolean {
    var count = 0

    val pm = context.packageManager
    val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)

    for (applicationInfo in packages) {
        try {
            val packageInfo = pm.getPackageInfo(applicationInfo.packageName,
                    PackageManager.GET_PERMISSIONS)

            // Get Permissions
            val requestedPermissions = packageInfo.requestedPermissions

            if (requestedPermissions != null) {
                for (i in requestedPermissions.indices) {
                    if (requestedPermissions[i] == "android.permission.ACCESS_MOCK_LOCATION" && applicationInfo.packageName != context.packageName) {
                        count++
                    }
                }
            }
        } catch (e: NameNotFoundException) {
            Log.e("Got exception ", e.message.toString())
        }

    }

    return if (count > 0) true else false
}

fun removeTestProvider(lm: LocationManager) {
    try {
        Log.d(TAG, "Removing Test providers")
        lm.removeTestProvider(LocationManager.GPS_PROVIDER);
    } catch (error: IllegalArgumentException) {
        Log.d(TAG, "Got exception in removing test provider"+ error.message.toString());
    }
}

fun isMockLocation(location: Location):Boolean{
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2 && location != null && location.isFromMockProvider()
}

fun isLocationEmpty(location: Location): Boolean {
    return location.latitude == 0.0 && location.longitude == 0.0
}

fun isLocationEmptyOrNull(location: Location?): Boolean {
    return location == null || location.latitude == 0.0 || location.longitude == 0.0
}

fun isLatLngEmpty(latLng: LatLng): Boolean {
    return latLng.latitude == 0.0 && latLng.longitude == 0.0
}

fun isLatLngEmptyOrNull(latLng: LatLng?): Boolean {
    return latLng == null || latLng.latitude == 0.0 || latLng.longitude == 0.0
}