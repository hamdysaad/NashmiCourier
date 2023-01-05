package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import android.util.Log
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.OutOfZoneNotification
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

@Singleton
class UpdateDriverLocationSingle @Inject constructor(
    private val socketService: SocketService,
    val auth: ShgardiAuthenticate,
    private val lastLocationPref: LastLocationPref,
    private val outOfZoneNotification: OutOfZoneNotification,
    private val runningShiftSingle: RunningShiftSingle,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    @ApplicationContext context: Context
) : BasePreferenceStorage(context) {

    private var refreshLocationJop: Job? = null
    private var getCurrentLocationResource: Resource<Location?>? = null
    private var getCurrentLocationResourceJob: Job? = null
    private var activity: AppBaseActivity<*>? = null
    private var updateLocationJob: Job? = null
    private val updateLocationDelayDefault = 15 * 1000L
    private var updateLcationDelay = updateLocationDelayDefault
    private var requestParam = SendDriverLocationModel()
    private var callback: ((Location?) -> Unit)? = null
    private var orderId: String? = getString("orderId", null)
    private fun getOrderId(): String? = orderId
    private var lastLocation: Location? = null
    private val rangeWithOrder = 20 //M
    private val rangeWithoutOrder = 500 //M
    private var canUpdateLocation = true

    var lastLocationLD = MutableLiveData<Resource<Location?>>()

    init {

        lastLocationPref.getLastLocation()?.let {
            lastLocationLD.postValue(Resource.success(Location("").apply {
                latitude = it.latitude
                longitude = it.longitude
            }))
        }

        CoroutineScope(Dispatchers.Main).launch {
            observerRunningShift()
            auth.getOnAuthenticatedAbservable().observeForever {
                if (it.accessToken.isNullOrEmpty().not())
                    updateLocation()
                else
                    stopUpdateLocation()
            }
        }
    }

    private fun stopUpdateLocation() {
        updateLocationJob?.cancel()
    }

    fun enableUpdateLocation(mCanUpdateLocation: Boolean) {
        canUpdateLocation = mCanUpdateLocation
        refreshGetCurrentLocation()
    }

    fun requestLocationUpdate(activity: AppBaseActivity<*>) {
        Timber.e("requestLocationUpdate")
        this.activity = activity
        updateLcationDelay = updateLocationDelayDefault
        refreshGetCurrentLocation()
    }

    private fun updateLocation(count: Int = 1) {
        val activity = activity ?: return
        if (count > 5) {
            setCurrentLocationResource(Resource.Companion.error(null))
            return
        }
        activity.getLocationBuilder()
            ?.addOnLoading {
                setCurrentLocationResource(Resource.loading())
            }?.addOnSuccess {
                if (it == null) {
                    updateLocationJob?.cancel()
                    refreshLocationJop?.cancel()
                    updateLocation(count + 1)
                }
                onLocationSuccess(it)
                updateLocationJob?.cancel()
                refreshLocationJop?.cancel()
                updateLocationJob = CoroutineScope(Dispatchers.IO).launch {
                    delay(updateLcationDelay)
                    updateLocation()
                }
            }?.addOnError {
                lastLocationLD.postValue(Resource.error(null))
                setCurrentLocationResource(lastLocationLD.value)
                updateLocation()
            }?.addOnPermissionDeny {
                lastLocationLD.postValue(Resource.error(null))
            }?.getCurrentLocation()

        refreshLocationJop?.cancel()
        refreshLocationJop = CoroutineScope(Dispatchers.IO).launch {
            delay(1 * 60 * 1000L)
            updateLocation()
        }
    }

    private fun onLocationSuccess(it: Location?) {
        lastLocationLD.postValue(Resource.success(it))
        invokeUpdateLocation(it)
        setCurrentLocationResource(lastLocationLD.value)
    }

    private fun setCurrentLocationResource(resource: Resource<Location?>?) {
        getCurrentLocationResource = resource
        getCurrentLocationResourceJob?.cancel()
        if (resource?.status == Status.LOADING) {
            getCurrentLocationResourceJob = CoroutineScope(Dispatchers.IO).launch {
                delay(30 * 1000L)
                getCurrentLocationResource = Resource.error(null)
            }
        }
    }

    private fun observerRunningShift() {
        runningShiftSingle.runningShiftLD.observeForever {
            val hasRunningShift = if (it != null) true else null
            requestParam.isInGuaranteeShift = hasRunningShift
            requestParam.zoneId = it?.zoneId
        }
    }

    fun setOrderId(value: String?) {
        orderId = value
        putString("orderId", orderId)
    }

    fun blockForceAssign() {
        Timber.e("blockForceAssign")
        requestParam.hasAssigningOrder = true
        invokeUpdateLocation()
        releaseForceAssign(GeneralConfig.instance?.oneToOneTimerAcceptance ?: 0)
    }

    private fun releaseForceAssign(timer: Int = 0) {
        CoroutineScope(Dispatchers.Default).launch {
            delay(1000 * timer.toLong())
            releaseForceAssign()
        }
    }

    fun releaseForceAssign() {
        requestParam.hasAssigningOrder = null
        invokeUpdateLocation()
    }


    private fun invokeUpdateLocation(location: Location? = lastLocation) {
        lastLocationPref.saveLastLocation(location?.toShgardiLatLng())
        if (!canUpdateLocation)
            return
        CoroutineScope(Dispatchers.IO).launch {
            requestParam.orderId = getOrderId()
            location ?: return@launch
            requestParam.location = LocationLatLng(location.latitude, location.longitude)
            runningShiftSingle.polygonLD.value?.let { polygon ->
                location.toShgardiLatLng().let { currentLocation ->
                    requestParam.isInBoundingGeofencing = PolygonFactory.getPolygonInstance(context)
                        .containsLocation(currentLocation, polygon.getPoints(), false)
                }
            }
            outOfZoneNotification.check(requestParam)
            socketService.invoke(UPDATE_DRIVER_LOCATION, requestParam)
            callback?.invoke(location)
            lastLocation = location
        }
    }

    private fun isLocationWithOrderInRange(it: Location): Boolean {
        lastLocation ?: return false
        return calculateTheDiff(rangeWithOrder, it)
    }

    private fun isLocationWithoutOrderInRange(it: Location): Boolean {
        lastLocation ?: return false
        return calculateTheDiff(rangeWithoutOrder, it)

    }

    private fun calculateTheDiff(range: Int, location: Location): Boolean {
        val distance = location.distanceTo(lastLocation!!).absoluteValue
        Timber.e("distance : $distance")
        val b = distance < range
        Timber.e("calculateTheDiff , b : $b")
        return b
    }

    fun getLastLocation() = lastLocationLD.value?.data?.toShgardiLatLng()


    fun refreshGetCurrentLocation() {
        CoroutineScope(Dispatchers.Default).launch {
            val driverStatus = getDriverStatusUseCase.invoke()
            val isOnline = driverStatus.data?.isOn == true
            val isActive = driverStatus.data?.isActive == true
            val isSuspended = driverStatus.data?.isSuspended == true
            if(isOnline && isActive && !isSuspended)
                updateLocation()
        }
    }

    fun setIsDedicated(isDedicatedCourier: Boolean) {
        requestParam.isDedicatedCourier = if (isDedicatedCourier) true else null
    }
}