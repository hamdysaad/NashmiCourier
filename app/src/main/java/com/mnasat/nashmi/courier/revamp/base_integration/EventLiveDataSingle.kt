package com.mnasat.nashmi.courier.revamp.base_integration

import android.content.Context
import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.utilis.SingleLiveEvent
import com.mnasat.nashmi.courier.utilis.UpdateDriverLocationSingle

class EventLiveDataSingle private constructor(val context: Context, val updateDriverLocationSingle: UpdateDriverLocationSingle) {


    val dispatchedOrderLD = SingleLiveEvent<String>()
    val orderDeliveredLD = MutableLiveData<String?>()
    val orderCanceledLD = SingleLiveEvent<String>()
    val eventLiveData = SingleLiveEvent<Any>()
    val updateLocationLD = SingleLiveEvent<Location?>()

    val suspendUserLiveData = SingleLiveEvent<String>()


    val suspendUserObserver = Observer<String> {


    }

    val orderDeliveredObserver = Observer<String?> {

    }


    val dispatchedOrderObserver = Observer<String> {
    }

    val eventLiveDataObserver = Observer<Any> { event ->

    }


    init {
        registerObservers()
    }


    //on foreground state
    fun registerObservers() {

        try {
            updateLocationLD.observeForever{updateDriverLocationSingle.onDriverLocationChange(it)}
            eventLiveData.observeForever(eventLiveDataObserver)
            dispatchedOrderLD.observeForever(dispatchedOrderObserver)
            orderDeliveredLD.observeForever(orderDeliveredObserver)
            suspendUserLiveData.observeForever(suspendUserObserver)
        } catch (ex: Exception) {
        }

    }

    //on background state
    fun unRegisterObservers() {
        eventLiveData.removeObserver(eventLiveDataObserver)
        dispatchedOrderLD.removeObserver(dispatchedOrderObserver)
        orderDeliveredLD.removeObserver(orderDeliveredObserver)
        suspendUserLiveData.removeObserver(suspendUserObserver)
    }

    fun updateLocation(location: Location?) {

        location?.let { updateLocationLD.postValue(it) }
    }


    companion object {
        private var instance: EventLiveDataSingle? = null

        @Synchronized
        fun getInstance(context: Context , updateDriverLocationSingle: UpdateDriverLocationSingle): EventLiveDataSingle? {
            if (instance == null)
                instance = EventLiveDataSingle(context , updateDriverLocationSingle)

            return instance
        }


    }
}