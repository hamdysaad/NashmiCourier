package base.shgardi.basestructure.huawei.location_handler

import android.annotation.SuppressLint
import android.content.IntentSender
import android.os.Looper
import com.huawei.hms.common.ResolvableApiException
import com.huawei.hms.location.*
import timber.log.Timber
import java.lang.Exception


open class AppFusedCurrentLocationHmsLocation(
    private val locationResolveForResult: LocationResolveForResult,
    locationPermissionHandler: LocationPermissionHandler
) : BaseLocationHandler(locationPermissionHandler) {

    private lateinit var mLocationRequest: LocationRequest
    private lateinit var mLocationCallback: LocationCallback
    private var fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(activity.applicationContext)


    @SuppressLint("MissingPermission")
    @Synchronized
    override fun getLastKnownLocation() {
        mLocationRequest = LocationRequest.create()
        // Set the location update interval (in milliseconds).
        // Set the location update interval (in milliseconds).
        mLocationRequest.interval = getLocationIntervalRequest()
        // Set the location type.
        // Set the location type.
        mLocationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        mLocationCallback = object : LocationCallback() {
            override fun onLocationAvailability(p0: LocationAvailability?) {
                super.onLocationAvailability(p0)
                Timber.e(" isLocationAvailable  ${p0?.isLocationAvailable} ")
                if (p0?.isLocationAvailable == false)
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
                Timber.e("settingsClient : addOnSuccessListener %s", it?.locationSettingsStates?.toString())
                //getLast Location
                getLastLocationFromProvider()
            } // Define callback for failure in checking the device location settings.
            .addOnFailureListener { e ->
                Timber.e("settingsClient : addOnFailureListener %s", e.localizedMessage)
                onException(e)
            }
    }

    private fun onException(e: Exception) {
        e.printStackTrace()
        if (e is ResolvableApiException) {
            // Location settings are not satisfied, but this can be fixed
            // by showing the user a dialog.
            try {
                // Show the dialog by calling startResolutionForResult(),
                // and check the result in onActivityResult().
                locationResolveForResult?.startResolveForResult(e)
            } catch (sendEx: IntentSender.SendIntentException) {
                // Ignore the error.
                sendEx.printStackTrace()
            }
        }
    }

    open fun onRequestUpdatesSuccess(param: LocationCallback) {
        fusedLocationClient.removeLocationUpdates(param)
    }

    @SuppressLint("MissingPermission")
    open fun getLastLocationFromProvider() {
        Timber.e("getLastLocationFromProvider")
        fusedLocationClient
            .lastLocation
            .addOnFailureListener {
                Timber.e("getLastLocationFromProvider : addOnFailureListener : ${it.localizedMessage}")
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
        fusedLocationClient.removeLocationUpdates(mLocationCallback)
        // Initiate location requests when the location settings meet the requirements.
        fusedLocationClient.requestLocationUpdates(
            mLocationRequest,
            mLocationCallback,
            Looper.getMainLooper()
        ).addOnSuccessListener {
            Timber.e("requestUpdateLocation : addOnSuccessListener")
        }.addOnFailureListener {
            Timber.e("requestUpdateLocation : addOnFailureListener ${it.message}")
            onException(it)
        }
    }

    override fun stopLocationUpdates() {
        Timber.e("stopLocationUpdates")
        fusedLocationClient.removeLocationUpdates(mLocationCallback)
    }

}