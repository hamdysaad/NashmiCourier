package base.shgardi.basestructure.huawei.location_handler

import android.content.Context
import android.location.Location
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.utils.HmsGmsUtil
import timber.log.Timber

open class LocationHandler(protected val activity: BaseActivity<*> , ignoreAccessBackgroundPermission: Boolean) : LocationPermissionListener,
    LocationResolverListener {

    protected var baseLocationHandler: BaseLocationHandler? = null
    protected var baseUpdateLocationHandler: BaseLocationHandler? = null
    protected var currentLocationLocationHandler: BaseLocationHandler? = null


    protected var locationResolve: LocationResolveForResult =
        LocationResolveForResult(activity, getLocationResolveListener())
    protected var locationPermission: LocationPermissionHandler =
        LocationPermissionHandler(activity, getLocationPermissionListener(), ignoreAccessBackgroundPermission)

    /*GMS UPDATE LOCATION */
    open var updateLocationGmsBaseHandler: BaseLocationHandler =
        AppFusedCurrentLocationGmsUpdateLocation(
            locationResolve,
            locationPermission,
        )

    /*HMS UPDATE LOCATION*/
    protected open var updateLocationHmsBaseHandler: BaseLocationHandler =
        AppFusedCurrentLocationHmsUpdateLocation(
            locationResolve,
            locationPermission,
        )


    /*GMS GET LOCATION*/
    protected open val gmsBaseHandler: BaseLocationHandler = AppFusedGmsLocation(
        locationResolve,
        locationPermission,
    )

    /*HMS GET LOCATION*/
    protected open val hmsBaseHandler: BaseLocationHandler = AppFusedHmsLocation(
        locationResolve,
        locationPermission,
    )


    /*GMS GET CURRENT LOCATION*/
    protected open val currentLocationGmsLocation: BaseLocationHandler =
        AppFusedCurrentLocationGmsLocation(
            locationResolve,
            locationPermission,
        )

    /*HMS GET CURRENT LOCATION*/
    protected open val currentLocationHmsLocation: BaseLocationHandler =
        AppFusedCurrentLocationHmsLocation(
            locationResolve,
            locationPermission,
        )

    protected open fun getBaseLocation(): BaseLocationHandler? {

        baseLocationHandler = if (isGms(locationPermission.activity))
            gmsBaseHandler
        else
            hmsBaseHandler

        return baseLocationHandler

    }

    protected open fun getBaseCurrentLocation(): BaseLocationHandler? {

        currentLocationLocationHandler = if (isGms(locationPermission.activity))
            currentLocationGmsLocation
        else
            currentLocationHmsLocation

        return currentLocationLocationHandler

    }

    protected open fun getBaseUpdateLocation(locationIntervalRequest: Long? = null): BaseLocationHandler? {

        updateLocationGmsBaseHandler.setLocationIntervalRequest(locationIntervalRequest)
        updateLocationHmsBaseHandler.setLocationIntervalRequest(locationIntervalRequest)

        baseUpdateLocationHandler = if (isGms(locationPermission.activity))
            updateLocationGmsBaseHandler
        else
            updateLocationHmsBaseHandler

        return baseUpdateLocationHandler

    }

    open fun resetUpdateLocation() {
        updateLocationGmsBaseHandler = AppFusedCurrentLocationGmsUpdateLocation(
            locationResolve,
            locationPermission,
        )

        /*HMS UPDATE LOCATION*/
        updateLocationHmsBaseHandler = AppFusedCurrentLocationHmsUpdateLocation(
            locationResolve,
            locationPermission,
        )
    }


    private fun isGms(context: Context?): Boolean {
        return HmsGmsUtil.isGmsAvailable(context)
    }

    protected fun getLocation(listener: LocationListener) {
        getBaseLocation()?.getLocation(listener)
    }


    protected fun getCurrentLocation(listener: LocationListener) {
        getBaseCurrentLocation()?.getLocation(listener)
    }

    protected fun requestUpdateLocation(
        listener: LocationListener,
        locationIntervalRequest: Long? = null
    ) {
        getBaseUpdateLocation(locationIntervalRequest)?.getLocation(listener)
    }

    override fun onPermissionDenied() {
        baseLocationHandler?.onPermissionDenied()
        baseUpdateLocationHandler?.onPermissionDenied()
        currentLocationLocationHandler?.onPermissionDenied()
    }

    override fun onPermissionGranted() {
        baseLocationHandler?.retry()
        baseUpdateLocationHandler?.retry()
        currentLocationLocationHandler?.retry()
    }


    override fun onResultOK() {
        Timber.e("onResultOK")
        baseLocationHandler?.retry()
        baseUpdateLocationHandler?.retry()
        currentLocationLocationHandler?.retry()
    }

    override fun onResultNo() {
        Timber.e("onResultNo")
        baseLocationHandler?.setError()
        baseUpdateLocationHandler?.setError()
        currentLocationLocationHandler?.setError()
    }


    fun builder(): LocationHandlerBuilder {
        return LocationHandlerBuilder(this)
    }

    private fun getLocationResolveListener(): LocationResolverListener = this

    private fun getLocationPermissionListener(): LocationPermissionListener = this

    fun stopLocationUpdates() {
        baseUpdateLocationHandler?.stopLocationUpdates()
    }

    fun resumeLocationUpdates() {
        baseUpdateLocationHandler?.resumeLocationUpdates()
    }

    class LocationHandlerBuilder(private val locationHandler: LocationHandler) {

        private var onErrorCallback: (() -> Unit)? = null
        private var onLoadingCallback: (() -> Unit)? = null
        private var onDismissLoadingCallback: (() -> Unit)? = null
        private var onSuccessCallback: ((Location?) -> Unit)? = null
        private var onPermissionDeniedCallback: (() -> Unit)? = null


        fun addOnSuccess(callback: (Location?) -> Unit): LocationHandlerBuilder {
            this.onSuccessCallback = callback
            return this
        }

        fun addOnLoading(callback: () -> Unit): LocationHandlerBuilder {
            this.onLoadingCallback = callback
            return this
        }

        fun addOnDismissLoading(callback: () -> Unit): LocationHandlerBuilder {
            this.onDismissLoadingCallback = callback
            return this
        }

        fun addOnError(callback: () -> Unit): LocationHandlerBuilder {
            this.onErrorCallback = callback
            return this
        }

        fun addOnPermissionDeny(callback: () -> Unit): LocationHandlerBuilder {
            this.onPermissionDeniedCallback = callback
            return this
        }

        fun getLocation() {
            Timber.e("getLocation")
            locationHandler.getLocation(LocationListenerImpl(this))
        }

        fun requestUpdateLocation(locationIntervalRequest: Long? = null) {
            Timber.e("requestUpdateLocation")
            locationHandler.requestUpdateLocation(
                LocationListenerImpl(this),
                locationIntervalRequest
            )
        }

        fun getCurrentLocation() {
            Timber.e("getCurrentLocation")
            locationHandler.getCurrentLocation(LocationListenerImpl(this))
        }

        fun invokeLoading() {
            onLoadingCallback?.invoke()
        }

        fun invokeDismissLoading() {
            onDismissLoadingCallback?.invoke()

        }

        fun invokeOnPermissionDenied() {
            onPermissionDeniedCallback?.invoke()
        }

        fun invokeError() {
            onErrorCallback?.invoke()
            locationHandler.resetUpdateLocation()

        }

        fun invokeSuccessLocation(location: Location) {
            onSuccessCallback?.invoke(location)
        }
    }

    class LocationListenerImpl(private val locationHandlerBuilder: LocationHandlerBuilder) :
        LocationListener {

        override fun onLoading() {
            Timber.e("onLoading")
            locationHandlerBuilder.invokeLoading()
        }

        override fun onPermissionDenied() {
            Timber.e("onPermissionDenied")
            locationHandlerBuilder.invokeDismissLoading()
            locationHandlerBuilder.invokeOnPermissionDenied()

        }

        override fun onError() {
            Timber.e("onError")
            locationHandlerBuilder.invokeDismissLoading()
            locationHandlerBuilder.invokeError()
        }

        override fun onSuccess(location: Location) {
            Timber.e("onSuccess $location")
            locationHandlerBuilder.invokeDismissLoading()
            locationHandlerBuilder.invokeSuccessLocation(location)
        }

    }

}