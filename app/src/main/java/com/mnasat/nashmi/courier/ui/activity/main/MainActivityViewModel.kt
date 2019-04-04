package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.driver_has_order_or_not_response.Response

class MainActivityViewModel : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse  = GetDriverOrderStatesResponse()
    var MLDDriverStateResponse = MutableLiveData<Response>()

    fun getDriverState(){
        driverStateResponse = mainActivityRepo.getDriverStates()
        if (driverStateResponse.response !=null){
            MLDDriverStateResponse.postValue(driverStateResponse.response)
        }

    }

}