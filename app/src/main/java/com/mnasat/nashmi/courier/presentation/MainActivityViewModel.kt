package com.mnasat.nashmi.courier.presentation

import android.util.Log
import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.source.repositries.MainActivityRepo
import com.mnasat.nashmi.courier.data.source.repositries.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.RateBody
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.presentation.utiles.STATUS_SUCCESS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class MainActivityViewModel(
    val signalRService: SignalRService,
    val orderProcessRepo: OrderProcessRepo
) : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse?>()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var rateStatusCode = MutableLiveData<Int>()
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    val profileInfoLiveData: MutableLiveData<Resource<ProfileResponse>> = MutableLiveData()
    val error: MutableLiveData<String> = MutableLiveData()

    private var myJob: Job? = null

    val isSuspended = signalRService.isCourierSuspended.asLiveData()

    init {
        reconnectSocket()
        isSuspended.observeForever {
            Log.d("isSuspended", it.toString())
        }
    }

    private fun reconnectSocket() {
        signalRService.reconnect()
    }


    fun getDriverStates(orderId: String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            mainActivityRepo.getDriverStates(orderId, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    driverStateResponse = response.body() as GetDriverOrderStatesResponse
                    mLDDriverStateResponse.postValue(response.body() as GetDriverOrderStatesResponse?)
                }

                override fun onFailure(response: Response<*>) {
                    error.postValue(response.code().toString())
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


    fun getUser() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val profileResponse = ApiManager().networkInterface.getProfileAsync().await()
                if (profileResponse.status.equals(STATUS_SUCCESS, true))
                    profileInfoLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = profileResponse.response
                        )
                    )
                else
                    profileInfoLiveData.postValue(
                        Resource(
                            status = Status.ERROR,
                            message = profileResponse.message
                        )
                    )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

    }


    fun rateUser(rateBody: RateBody) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderProcessRepo.rateUser(rateBody, object : ResponseListener {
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