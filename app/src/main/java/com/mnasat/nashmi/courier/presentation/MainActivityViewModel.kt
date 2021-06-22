package com.mnasat.nashmi.courier.presentation

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.data.source.repositries.MainActivityRepo
import com.mnasat.nashmi.courier.data.source.repositries.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.responses.BalanceResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.requests.RateUserRequest
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivityViewModel(
    val signalRService: SignalRService,
    val orderProcessRepo: OrderProcessRepo
) : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var balanceResponse = BalanceResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse?>()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var rateStatusCode = MutableLiveData<Int>()
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null

    //    var balanceResponseLiveData = MutableLiveData<BalanceResponse>()
    private var myJob: Job? = null


    init {
        reconnectSocket()
        viewModelScope.launch {
            mainActivityRepo.getBalance()
        }
    }

    private fun reconnectSocket() {
        signalRService.reconnect()
    }


    fun getDriverStates(orderId: String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            mainActivityRepo.getDriverStates(orderId, object : ResponseListener {
                override fun onSuccess(response: retrofit2.Response<*>) {
                    driverStateResponse = response.body() as GetDriverOrderStatesResponse
                    mLDDriverStateResponse.postValue(response.body() as GetDriverOrderStatesResponse?)
                }

                override fun onFailure(response: retrofit2.Response<*>) {
                    if (response.body() != null) {
                        driverStateResponse = response.body() as GetDriverOrderStatesResponse
                        mLDDriverStateResponse.postValue(driverStateResponse)
                    }
                }

                override fun onFailure() {

                }
            })
        }
    }

    val profileInfo: MutableLiveData<ProfileResponse.ProfileInfo> = MutableLiveData()
    val TAG = MainActivityViewModel::class.java.simpleName

    fun getUser() {
        //call Retrofit
        Log.d(TAG, "getProfileInfo is being called")
        val call: Call<ProfileResponse> =
            ApiManager().networkInterface.getProfile(/*"Bearer " + token*/)
        call.enqueue(object : Callback<ProfileResponse> {
            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.d(TAG, "getProfileInfo failed")
            }

            override fun onResponse(
                call: Call<ProfileResponse>,
                response: retrofit2.Response<ProfileResponse>
            ) {
                if (response.isSuccessful) {
                    Log.d(TAG, "getProfileInfo success")
                    profileInfo.value = response.body()!!.response
                    Log.d(TAG, "response:" + response.body()!!.response)
                }
            }
        })
    }


    fun rateUser(rateUserRequest: RateUserRequest) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderProcessRepo.rateUser(rateUserRequest, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    rateUserResponse = response.body() as RateUserResponse
                    observerRateResponse.postValue(rateUserResponse)
                    rateStatusCode.postValue(200)
                }

                override fun onFailure(response: Response<*>) {
                    if (response.body() != null) {
                        rateUserResponse = response.body() as RateUserResponse
                        observerRateResponse.postValue(rateUserResponse)

                    } else {
                        rateStatusCode.postValue(response.code())
                        if (response.code() != 401) {
                            observerRateResponse.postValue(rateUserResponse)
                        }
                    }
                    rateStatusCode.postValue(response.code())
                }

                override fun onFailure() {
                    rateStatusCode.postValue(500)
                }
            })
        }
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()

        signalRService.stopSocket()
    }


}