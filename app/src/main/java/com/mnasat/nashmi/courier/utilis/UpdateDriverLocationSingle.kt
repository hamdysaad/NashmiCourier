package com.mnasat.nashmi.courier.utilis

import android.location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.LocationLatLng
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import timber.log.Timber

class UpdateDriverLocationSingle(val signalRService: SignalRService ) {


    private var callback: ((Location?) -> Unit)? = null

    private var orderId: String? = null

    private fun getOrderId(): String? = orderId


    fun setOrderId(value: String?){

        orderId = value

    }

    fun setOnUpdateLocationCallback(callback: ((Location?) -> Unit)? = null) {
        this.callback = callback
    }


    fun onDriverLocationChange(it: Location?){

        Timber.e("update driver location ${it.toString()}")

        it ?: return

        val orderId = getOrderId() ?: ""

        val requestParam =  SendDriverLocationModel().apply {

            this.orderId = orderId
            location = LocationLatLng(it.latitude , it.longitude)
        }

        signalRService.invokeMethod(UPDATE_DRIVER_LOCATION,requestParam, {}, {})

        callback?.invoke(it)
    }
}