package com.mnasat.nashmi.courier.presentation.base

import android.content.Context
import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.distinctUntilChanged
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import timber.log.Timber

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

    val onLocationObserver = Observer<Location?> {
        Timber.e(" updateLocationLD.observeForever location : ${it.toString()}")
        updateDriverLocationSingle.onDriverLocationChange(it)
    }

    init {
        registerObservers()
    }


    //on foreground state
    fun registerObservers() {

        try {
            updateLocationLD.distinctUntilChanged().observeForever{updateDriverLocationSingle.onDriverLocationChange(it)}
            eventLiveData.observeForever(eventLiveDataObserver)
            dispatchedOrderLD.observeForever(dispatchedOrderObserver)
            orderDeliveredLD.observeForever(orderDeliveredObserver)
            suspendUserLiveData.observeForever(suspendUserObserver)
        } catch (ex: Exception) {
        }

    }

    //on background state
    fun unRegisterObservers() {

        updateLocationLD.removeObserver(onLocationObserver)
        eventLiveData.removeObserver(eventLiveDataObserver)
        dispatchedOrderLD.removeObserver(dispatchedOrderObserver)
        orderDeliveredLD.removeObserver(orderDeliveredObserver)
        suspendUserLiveData.removeObserver(suspendUserObserver)
    }

    fun updateLocation(location: Location?) {

        Timber.e("updateLocation location : ${location.toString()}")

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