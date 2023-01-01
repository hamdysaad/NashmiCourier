package base.shgardi.basestructure.huawei.location_handler

import android.annotation.SuppressLint
import android.content.IntentSender
import android.os.Looper
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.OnTokenCanceledListener
import timber.log.Timber
import java.lang.Exception

open class AppFusedCurrentLocationGmsLocation(
    private val locationResolveForResult: LocationResolveForResult,
    locationPermissionHandler: LocationPermissionHandler,
) : BaseLocationHandler(locationPermissionHandler) {


    private lateinit var mLocationRequest: LocationRequest
    private lateinit var mLocationCallback: LocationCallback
    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(activity.applicationContext)

    @SuppressLint("MissingPermission")
    override fun getLastKnownLocation() {
        Timber.e("getLastKnownLocation")

        mLocationRequest = LocationRequest.create()
        // Set the location update interval (in milliseconds).
        // Set the location update interval (in milliseconds).
        mLocationRequest.interval = getLocationIntervalRequest()
        // Set the location type.
        // Set the location type.
        mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        mLocationCallback = object : LocationCallback() {
            override fun onLocationAvailability(p0: LocationAvailability) {
                super.onLocationAvailability(p0)
                Timber.e(" isLocationAvailable  ${p0.isLocationAvailable}")
                if (!p0.isLocationAvailable)
                    setError()
            }
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)
                Timber.e("onLocationResult")
                for (location in locationResult.locations) {
                    if (location != null) {
                        Timber.e("onLocationResult $location")
                        setLocation(location)
                        onRequestUpdatesSuccess(mLocationCallback)
                        return
                    }
                    setError()
                }
            }
        }

        val settingsClient = LocationServices.getSettingsClient(activity)
        val builder = LocationSettingsRequest.Builder()
        builder.addLocationRequest(mLocationRequest)
        val locationSettingsRequest = builder.build()
        // Check the device location settings.
        settingsClient
            .checkLocationSettings(locationSettingsRequest) // Define callback for success in checking the device location settings.
            .addOnSuccessListener {
                Timber.e("settingsClient , addOnSuccessListener %s", it?.locationSettingsStates?.toString())
                //Get Current Location
                getLastLocationFromProvider()
            } // Define callback for failure in checking the device location settings.
            .addOnFailureListener { e ->
                Timber.e("settingsClient , addOnFailureListener %s", e.localizedMessage)
                onException(e)
            }
    }

    private fun onException(e: Exception) {
        if (e is ResolvableApiException) {
            // Location settings are not satisfied, but this can be fixed
            // by showing the user a dialog.
            try {
                // Show the dialog by calling startResolutionForResult(),
                // and check the result in onActivityResult().
                locationResolveForResult.startResolveForResult(e)
            } catch (sendEx: IntentSender.SendIntentException) {
                // Ignore the error.
                sendEx.printStackTrace()
            }
        }
    }

    open fun onRequestUpdatesSuccess(param: LocationCallback) {
        Timber.e("onRequestUpdatesSuccess $param")
        fusedLocationClient.removeLocationUpdates(param)
    }

    @SuppressLint("MissingPermission")
    open fun getLastLocationFromProvider() {
        Timber.e("getLastLocationFromProvider")
        fusedLocationClient
            .getCurrentLocation(
                LocationRequest.PRIORITY_HIGH_ACCURACY,
                object : CancellationToken() {
                    override fun isCancellationRequested(): Boolean = false
                    override fun onCanceledRequested(p0: OnTokenCanceledListener): CancellationToken {
                        return this
                    }
                })
            .addOnFailureListener {
                Timber.e("getLastLocationFromProvider ${it.localizedMessage}")
                onException(it)
            }.addOnSuccessListener {
                Timber.e("getLastLocationFromProvider : addOnSuccessListener : $it")
                if (it == null) {
                    requestUpdateLocation()
                    return@addOnSuccessListener
                }
                setLocation(it)
            }
    }

    @SuppressLint("MissingPermission")
   protected fun requestUpdateLocation() {
        Timber.e("requestUpdateLocation")
        fusedLocationClient.removeLocationUpdates(mLocationCallback)
        // Initiate location requests when the location settings meet the requirements.
        fusedLocationClient.requestLocationUpdates(
            mLocationRequest,
            mLocationCallback,
            Looper.getMainLooper()
        ).addOnSuccessListener {
            Timber.e("requestLocationUpdates : addOnSuccessListener")
        }.addOnFailureListener {
            Timber.e("requestLocationUpdates : addOnFailureListener ${it.message}")
            onException(it)
        }
    }

    override fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(mLocationCallback)
    }
}