package com.mnasat.nashmi.courier.ui

import android.annotation.SuppressLint
import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import android.util.Log
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.utilis.DISALLOWED_OPERATION
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response


class SharedViewModel : ViewModel() {
    val TAG = SharedViewModel::class.java.simpleName
    val issueInvoicePriceLiveData = MutableLiveData<String>()
    val walletValueLiveData = MutableLiveData<Double>()
    val receiveMessageResponse = MutableLiveData<Boolean>()
    val mSocketService = SocketService.instance
    val updatedLocationLiveData = MutableLiveData<Location>()
    val orderCancelledBySystemLiveData = MutableLiveData<Boolean>()
    val acceptOrderAutomaticallyLiveData = MutableLiveData<Boolean>()

    fun issueInvoicePrice(price : String){
        issueInvoicePriceLiveData.postValue(price)
    }

    fun locationUpdated(locationLat: String,locationLng: String){
        val driverUpdatedLocation = Location("")
        driverUpdatedLocation.latitude = locationLat.toDouble()
        driverUpdatedLocation.longitude = locationLng.toDouble()
        updatedLocationLiveData.postValue(driverUpdatedLocation)
    }


    fun orderCancelledBySystem(isOrderCancelled : Boolean){
        Log.d(TAG,"FCM order closed by system")
        orderCancelledBySystemLiveData.postValue(isOrderCancelled)
    }

    fun acceptOrderAutomatically(isAcceptOrder: Boolean){
        Log.d(TAG,"Accept order")
        acceptOrderAutomaticallyLiveData.postValue(isAcceptOrder)
    }


    fun updateWalletValue(walletValue : Double){
        walletValueLiveData.postValue(walletValue)
    }

    fun listenReceiveMessage() {
        mSocketService?.subscribe(RECEIVE_MESSAGE, HubEventListener {
            receiveMessageResponse.postValue(true)
        })
    }

}