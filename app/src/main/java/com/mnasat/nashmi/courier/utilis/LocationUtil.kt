package com.mnasat.nashmi.courier.utilis

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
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


val currentLatLng = MutableLiveData<Location>()
lateinit var locationRequest: LocationRequest
lateinit var fusedLocationClient: FusedLocationProviderClient
lateinit var locationCallback: LocationCallback
lateinit var lastLocation: Location

@SuppressLint("MissingPermission", "LongLogTag")
fun getCurrentLatLng(activity: Activity) {
    if (ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(
                activity,
                arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQUEST_CODE_LOCATION_PERMISSON
        )
        return
    }

    if (!::fusedLocationClient.isInitialized)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity)


    if (!::locationCallback.isInitialized)
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                if (!isLocationEmptyOrNull(p0.lastLocation)) {
                    currentLatLng.value = p0.lastLocation
                }
            }
        }



    if (!::locationRequest.isInitialized) {
        locationRequest = LocationRequest()
        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
    }


    val task = LocationServices.getSettingsClient(activity).checkLocationSettings(
            LocationSettingsRequest.Builder()
                    .addLocationRequest(locationRequest).build()
    )

    task.addOnSuccessListener {
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)

    }
    task.addOnFailureListener { e ->
        // 6
        if (e is ResolvableApiException) {
            // Location settings are not satisfied, but this can be fixed
            // by showing the user a dialog.
            try {
                // Show the dialog by calling startResolutionForResult(),
                // and check the result in onActivityResult().
                e.startResolutionForResult(
                        activity,
                        2
                )
            } catch (sendEx: IntentSender.SendIntentException) {
                // Ignore the error.
            }
        }
    }
}


fun stopLocationUpdates() {
    if (::fusedLocationClient.isInitialized && ::locationCallback.isInitialized)
        fusedLocationClient.removeLocationUpdates(locationCallback)
}
