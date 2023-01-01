package base.shgardi.basestructure.huawei.location_handler


import android.location.Location
import android.os.Build
import androidx.annotation.RequiresApi
import base.shgardi.basestructure.data_layer.Resource
import timber.log.Timber
import java.util.*

abstract class BaseLocationHandler(private val locationPermissionHandler: LocationPermissionHandler) {

    private var onPermissionDeniedCallback: (() -> Unit)? = null
    private var onResourceCallback: ((Resource<Location?>) -> Unit)? = null
    var activity = locationPermissionHandler.activity
    val listeners = LinkedList<LocationListener>()
    private var locationIntervalRequest : Long = 60000

    fun setLocationIntervalRequest(locationIntervalRequest : Long?){
        if (locationIntervalRequest != null) {
            this.locationIntervalRequest  = locationIntervalRequest
        }
    }

    open fun getLocationIntervalRequest(): Long  = locationIntervalRequest

    @Synchronized
    open fun setError() {
        while(listeners.isNotEmpty()){
            listeners.poll()?.onError()
        }
    }


    @Synchronized
    fun setLocation(location: Location?) {
        try {
            onSetLocationSuccess(location)
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }

    @Synchronized
    open fun onSetLocationSuccess(location: Location?) {
        while(listeners.isNotEmpty()){
            listeners.poll()?.let {
                if (location == null)
                    it.onError()
                else
                    it.onSuccess(location)
            }
        }
    }

    abstract fun getLastKnownLocation()

    fun getLocation(listener: LocationListener) {
        Timber.e("getLocation")
        listeners.add(listener)

        if(locationPermissionHandler.isRequestingPermission()){
            listener.onLoading()
            return
        }

//        val location = resource?.data
//        if(resource?.status == Status.SUCCESS && location != null) {
//            setLocation(location)
//            return
//        }
//        if(isRequestingPermission()) {
//            setLocation(null)
//            return
//        }
        tryGetLocation()
    }

    private fun isRequestingPermission(): Boolean = locationPermissionHandler.isRequestingPermission()

    @RequiresApi(Build.VERSION_CODES.M)
    private fun requestPermission() {
        locationPermissionHandler.requestRuntimeLocationPermission()
    }

    abstract fun stopLocationUpdates()

    fun resumeLocationUpdates() {
        getLastKnownLocation()
    }

    @Synchronized
    private fun tryGetLocation() {
        observeLoading()
        Timber.e("tryGetLocation")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (locationPermissionHandler.checkLocationPermission()) {
                getLastKnownLocation()
            } else
                requestPermission()
        } else
            getLastKnownLocation()
    }

    private fun observeLoading() {
        try {
            listeners.forEach {
                it.onLoading()
            }
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    }

    @Synchronized
    fun retry() {
        tryGetLocation()
    }

    @Synchronized
    fun onPermissionDenied() {
        while(listeners.isNotEmpty()){
            listeners.poll()?.onPermissionDenied()
        }
    }
}