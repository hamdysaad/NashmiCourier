package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.huawei.map_handler.PolygonFactory
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.OutOfZoneNotification
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import kotlinx.coroutines.*
import timber.log.Timber
import kotlin.math.absoluteValue

class UpdateDriverLocationSingle(
    val courierSignalRService: CourierSignalRService,
    context: Context
) : BasePreferenceStorage(context) {


    private var activity : AppBaseActivity<*>?= null

    private var updateLocationJob: Job? = null
    private val updateLocationDelayDefault = 20
    private var updateLcationDelay: Int = updateLocationDelayDefault
    private var requestParam = SendDriverLocationModel()
    private var callback: ((Location?) -> Unit)? = null

    private var orderId: String? = null
    private fun getOrderId(): String? = orderId
    private var lastLocation: Location? = null
    private val rangeWithOrder = 20 //M
    private val rangeWithoutOrder = 500 //M

    init {
        orderId = getString("orderId", "")
        observerRunningShift()
    }

    fun requestLocationUpdate(activity: AppBaseActivity<*>) {
        Timber.e("requestLocationUpdate")
        this.activity = activity
        updateLcationDelay = updateLocationDelayDefault
        updateLocation()
    }

    private fun updateLocation(count : Int = 1) {
        val activity = activity ?: return
        if(count > 5) return
        updateLocationJob?.cancel()
        updateLocationJob =  CoroutineScope(Dispatchers.IO).launch {
            val locationBuilder = activity.getLocationBuilder()
                ?.addOnSuccess {
                    Timber.e("requestLocationUpdate  addOnSuccess $it")
                    onDriverLocationChange(it)
                }?.addOnError {
                    updateLocation(count+1)
                }?.addOnPermissionDeny {
                    updateLocation(count+1)
                }
            while (true) {
                delay(updateLcationDelay * 1000L)
                Timber.e("requestLocationUpdate  while (true)")
                locationBuilder?.getCurrentLocation()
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

    fun setOnUpdateLocationCallback(callback: ((Location?) -> Unit)? = null) {
        this.callback = callback
    }


    fun onDriverLocationChange(location: Location?) {
        getOrderId()?.let { requestParam.orderId = it }
        location?.let {
            requestParam.location = LocationLatLng(location.latitude, location.longitude)
        }

        RunningShiftSingle.polygonLD.value?.let { polygon ->
            location?.toShgardiLatLng()?.let { currentLocation ->
                requestParam.isInBoundingGeofencing = PolygonFactory.getPolygonInstance(context)
                    .containsLocation(currentLocation, polygon.getPoints(), false)
            }
        }

        OutOfZoneNotification.check(requestParam)

        courierSignalRService.invokeMethod(UPDATE_DRIVER_LOCATION, requestParam, {}, {})

        callback?.invoke(location)

        lastLocation = location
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

    fun setUpdateLocationDelay(delay: Int) {
        updateLcationDelay = delay
        updateLocation()
    }

    fun resetUpdateLocationDelay() {
        updateLcationDelay = updateLocationDelayDefault
        updateLocation()
    }
}