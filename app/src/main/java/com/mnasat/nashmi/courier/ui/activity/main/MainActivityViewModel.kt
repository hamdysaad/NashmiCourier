package com.mnasat.nashmi.courier.ui.activity.main

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivityViewModel : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse>()
    private var myJob: Job? = null

  /*  fun getDriverState() {
        mLDDriverStateResponse = mainActivityRepo.getDriverStates()
    }
*/


    fun getDriverStates() {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            mainActivityRepo?.getDriverStates(object : ResponseListener {
                override fun onSuccess(response: retrofit2.Response<*>) {
                    driverStateResponse = response.body() as GetDriverOrderStatesResponse
                    mLDDriverStateResponse.postValue(driverStateResponse)


                }

                override fun onFailure(response: retrofit2.Response<*>) {
                    if (response.body() !=null){
                        driverStateResponse = response.body() as GetDriverOrderStatesResponse
                        mLDDriverStateResponse.postValue(driverStateResponse)

                    }
                }

                override fun onFailure() {

                }
            })
        }
    }


    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}