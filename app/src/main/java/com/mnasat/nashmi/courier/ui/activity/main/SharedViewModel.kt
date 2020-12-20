package com.mnasat.nashmi.courier.ui.activity.main

import android.location.Location
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.service.signalr.SignalRService

import com.mnasat.nashmi.courier.utilis.Parser
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.koin.core.KoinComponent
import org.koin.core.inject
import timber.log.Timber


class SharedViewModel(val signalRService: SignalRService) : ViewModel() , KoinComponent{


    val TAG = SharedViewModel::class.java.simpleName
    val issueInvoicePriceLiveData = MutableLiveData<String>()
    val walletValueLiveData = MutableLiveData<Double>()
    val receiveMessageResponse = MutableLiveData<Boolean>()
//    val mSocketService = signalRService
    val updatedLocationLiveData = MutableLiveData<Location>()
    val orderCancelledBySystemLiveData = MutableLiveData<Boolean>()
    val fcmNewOrder = MutableLiveData<String>()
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

    fun newOrder(newOrder : String){
        Log.d("TestingNewOrder ", "posting newOrder to liveData id"+newOrder)
        fcmNewOrder.postValue(newOrder)
    }

    fun acceptOrderAutomatically(isAcceptOrder: Boolean){
        Log.d(TAG,"Accept order")
        acceptOrderAutomaticallyLiveData.postValue(isAcceptOrder)
    }


    fun updateWalletValue(walletValue : Double){
        walletValueLiveData.postValue(walletValue)
    }

    fun listenReceiveMessage() {

    /*    signalRService.receiveMessage!!.
        subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
            receiveMessageResponse.postValue(true)
                })*/

    }

}