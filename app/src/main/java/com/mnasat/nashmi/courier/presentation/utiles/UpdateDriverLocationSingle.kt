package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import base.shgardi.basestructure.base.BasePreferenceStorage
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import timber.log.Timber

class UpdateDriverLocationSingle(val signalRService: SignalRService , context: Context) : BasePreferenceStorage(context){


    private var callback: ((Location?) -> Unit)? = null

    private var orderId: String? = null

    private fun getOrderId(): String? = orderId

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

        val requestParam =  SendDriverLocationModel().apply {

            this.orderId = orderId
            location = LocationLatLng(it.latitude , it.longitude)
        }

        signalRService.invokeMethod(UPDATE_DRIVER_LOCATION,requestParam, {}, {})

        callback?.invoke(it)
    }
}