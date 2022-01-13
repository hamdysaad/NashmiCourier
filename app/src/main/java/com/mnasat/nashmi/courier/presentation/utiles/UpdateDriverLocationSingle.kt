package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import base.shgardi.basestructure.base.BasePreferenceStorage
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import timber.log.Timber
import kotlin.math.absoluteValue

class UpdateDriverLocationSingle(val courierSignalRService: CourierSignalRService, context: Context) : BasePreferenceStorage(context){


    private var callback: ((Location?) -> Unit)? = null

    private var orderId: String? = null

    private fun getOrderId(): String? = orderId
    private var lastLocation : Location ? = null
    private val rangeWithOrder = 20 //M
    private val rangeWithoutOrder = 500 //M

    init {
        orderId = getString("orderId" , "")
    }

    fun setOrderId(value: String?){
        orderId = value
        putString("orderId" , orderId)
    }

    fun setOnUpdateLocationCallback(callback: ((Location?) -> Unit)? = null) {
        this.callback = callback
    }


    fun onDriverLocationChange(it: Location?){

        Timber.e("update driver location ${it.toString()}")

        it ?: return

        val orderId = getOrderId() ?: ""

        if(orderId.isEmpty() && isLocationWithoutOrderInRange(it)) return

        if(orderId.isEmpty().not() && isLocationWithOrderInRange(it)) return


        val requestParam =  SendDriverLocationModel().apply {

            this.orderId = orderId
            location = LocationLatLng(it.latitude , it.longitude)
        }

        courierSignalRService.invokeMethod(UPDATE_DRIVER_LOCATION,requestParam, {}, {})

        callback?.invoke(it)

        lastLocation = it
    }

    private fun isLocationWithOrderInRange(it: Location): Boolean {
        lastLocation ?: return false
        return  calculateTheDiff(rangeWithOrder , it)
    }

    private fun isLocationWithoutOrderInRange(it: Location): Boolean {
        lastLocation ?: return false
        return calculateTheDiff(rangeWithoutOrder , it)

    }

    private fun calculateTheDiff(range: Int, location: Location): Boolean {
        val distance = location.distanceTo(lastLocation).absoluteValue
        Timber.e("distance : $distance")
        val b = distance < range
        Timber.e("calculateTheDiff , b : $b")
        return  b
    }
}