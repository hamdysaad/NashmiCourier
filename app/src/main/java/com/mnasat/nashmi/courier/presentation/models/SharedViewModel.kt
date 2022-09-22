package com.mnasat.nashmi.courier.presentation.models

import android.location.Location
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class SharedViewModel @Inject constructor() : ViewModel() {


    val TAG = SharedViewModel::class.java.simpleName

    //    val mSocketService = signalRService
    val updatedLocationLiveData = MutableLiveData<Location>()
    val acceptOrderAutomaticallyLiveData = MutableLiveData<Boolean>()


    fun locationUpdated(locationLat: String, locationLng: String) {
        val driverUpdatedLocation = Location("")
        driverUpdatedLocation.latitude = locationLat.toDouble()
        driverUpdatedLocation.longitude = locationLng.toDouble()
        updatedLocationLiveData.postValue(driverUpdatedLocation)
    }


    fun acceptOrderAutomatically(isAcceptOrder: Boolean) {
        Log.d(TAG, "Accept order")
        acceptOrderAutomaticallyLiveData.postValue(isAcceptOrder)
    }

}