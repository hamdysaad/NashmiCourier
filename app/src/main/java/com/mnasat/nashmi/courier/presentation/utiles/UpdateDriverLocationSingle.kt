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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.math.absoluteValue

class UpdateDriverLocationSingle(
    val courierSignalRService: CourierSignalRService,
    context: Context
) : BasePreferenceStorage(context) {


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
        CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(30L * 1000L)
                activity.getLocationBuilder()?.addOnSuccess {
                    onDriverLocationChange(it)
                }?.getCurrentLocation()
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
}