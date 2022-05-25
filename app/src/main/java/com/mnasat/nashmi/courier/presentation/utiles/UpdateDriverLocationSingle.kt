package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.OutOfZoneNotification
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import kotlinx.coroutines.*
import timber.log.Timber
import kotlin.math.absoluteValue

class UpdateDriverLocationSingle(
    val socketService: SocketService,
    val auth: ShgardiAuthenticate,
    context: Context
) : BasePreferenceStorage(context) {

    private var activity: AppBaseActivity<*>? = null
    private var updateLocationJob: Job? = null
    private val updateLocationDelayDefault = 15
    private var updateLcationDelay: Int = updateLocationDelayDefault
    private var requestParam = SendDriverLocationModel()
    private var callback: ((Location?) -> Unit)? = null
    private var orderId: String? = getString("orderId", null)
    private fun getOrderId(): String? = orderId
    private var lastLocation: Location? = null
    private val rangeWithOrder = 20 //M
    private val rangeWithoutOrder = 500 //M
    private var canUpdateLocation = true

    var lastLocationLD = MutableLiveData<Location?>()


    init {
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
    }

    fun requestLocationUpdate(activity: AppBaseActivity<*>) {
        Timber.e("requestLocationUpdate")
        this.activity = activity
        updateLcationDelay = updateLocationDelayDefault
        updateLocation()
    }

    private fun updateLocation(count: Int = 1) {
        val activity = activity ?: return
        if (count > 5) return
        updateLocationJob?.cancel()
        updateLocationJob = CoroutineScope(Dispatchers.IO).launch {
            val locationBuilder = activity.getLocationBuilder()
                ?.addOnSuccess {
                    invokeUpdateLocation(it)
                }?.addOnError {
                    updateLocation(count + 1)
                }?.addOnPermissionDeny {
                    updateLocation(count + 1)
                }
            while (true) {
                locationBuilder?.getCurrentLocation()
                delay(updateLcationDelay * 1000L)
            }
        }
    }

    private fun observerRunningShift() {
        RunningShiftSingle.runningShiftLD.observeForever {
            requestParam.isInGuaranteeShift = it != null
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

    fun releaseForceAssign(timer: Int = 0) {
        CoroutineScope(Dispatchers.IO).launch {
            delay(1000 * timer.toLong())
            requestParam.hasAssigningOrder = null
            invokeUpdateLocation()
        }
    }

    fun setOnUpdateLocationCallback(callback: ((Location?) -> Unit)? = null) {
        this.callback = callback
    }


    fun invokeUpdateLocation(location: Location? = lastLocation) {
        if (!canUpdateLocation)
            return

        CoroutineScope(Dispatchers.IO).launch {
            requestParam.orderId = getOrderId()
            location ?: return@launch
            requestParam.location = LocationLatLng(location.latitude, location.longitude)
            RunningShiftSingle.polygonLD.value?.let { polygon ->
                location.toShgardiLatLng()?.let { currentLocation ->
                    requestParam.isInBoundingGeofencing = PolygonFactory.getPolygonInstance(context)
                        .containsLocation(currentLocation, polygon.getPoints(), false)
                }
            }
            OutOfZoneNotification.check(requestParam)
            socketService.invoke(UPDATE_DRIVER_LOCATION, requestParam)
            callback?.invoke(location)
            lastLocation = location
            lastLocationLD.postValue(lastLocation)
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
        val distance = location.distanceTo(lastLocation).absoluteValue
        Timber.e("distance : $distance")
        val b = distance < range
        Timber.e("calculateTheDiff , b : $b")
        return b
    }
}