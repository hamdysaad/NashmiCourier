package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response

class MainActivityViewModel : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse  = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse>()

    fun getDriverState(){
        /*driverStateResponse = mainActivityRepo.getDriverStates()
        if (driverStateResponse.response !=null){*/
//            mLDDriverStateResponse.postValue(driverStateResponse)
            mLDDriverStateResponse = mainActivityRepo.getDriverStates()
//        }

    }



}