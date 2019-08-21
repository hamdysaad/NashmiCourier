package com.mnasat.nashmi.courier.ui.activity.main

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.balance.BalanceResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.ui.activity.verification.VerificationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback

class MainActivityViewModel : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var balanceResponse = BalanceResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse>()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var balanceResponseLiveData = MutableLiveData<BalanceResponse>()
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



    fun isDriverHasOrder() {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            mainActivityRepo?.getDriverStates(object : ResponseListener {
                override fun onSuccess(response: retrofit2.Response<*>) {
                    driverStateResponse = response.body() as GetDriverOrderStatesResponse
                    isDriverHasOrderLiveData.postValue(driverStateResponse)
                }

                override fun onFailure(response: retrofit2.Response<*>) {
                    if (response.body() !=null){
                        driverStateResponse = response.body() as GetDriverOrderStatesResponse
                        isDriverHasOrderLiveData.postValue(driverStateResponse)
                    }
                }

                override fun onFailure() {

                }
            })
        }
    }

    val profileInfo: MutableLiveData<ProfileResponse.ProfileInfo> = MutableLiveData()
    val TAG = VerificationViewModel::class.java.simpleName

    fun getUser() {
        //call Retrofit
        Log.d(TAG,"getProfileInfo is being called")
        val call: Call<ProfileResponse> = ApiManager().networkInterface.getProfile(/*"Bearer " + token*/)
        call.enqueue(object : Callback<ProfileResponse> {
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.d(TAG,"getProfileInfo failed")
            }
            override fun onResponse(call: Call<ProfileResponse>, response: retrofit2.Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    Log.d(TAG,"getProfileInfo success")
                    profileInfo.value = response.body()!!.response
                    Log.d(TAG,"response:"+response.body()!!.response)
                }
            }
        })
    }


    fun getBalance(){
        myJob = CoroutineScope(Dispatchers.IO).launch {
            mainActivityRepo?.getBalance(object : ResponseListener {
                override fun onSuccess(response: retrofit2.Response<*>) {
                    balanceResponse = response.body() as BalanceResponse
                    balanceResponseLiveData.postValue(balanceResponse)
                }

                override fun onFailure(response: retrofit2.Response<*>) {
                    if (response.body() !=null){
                        balanceResponse = response.body() as BalanceResponse
                        balanceResponseLiveData.postValue(balanceResponse)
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