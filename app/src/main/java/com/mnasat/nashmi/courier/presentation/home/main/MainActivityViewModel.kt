package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.repositories.repositries.MainActivityRepo
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.RateBody
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
        private val courierSignalRService: CourierSignalRService,
        private val orderProcessRepo: OrderProcessRepo,
        private val socketConnectionUseCase: SocketConnectionUseCase
) : ViewModel() {

    var mainActivityRepo = MainActivityRepo()
    var driverStateResponse = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse?>()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var rateStatusCode = MutableLiveData<Int>()
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    val error: MutableLiveData<String> = MutableLiveData()

    private var myJob: Job? = null

    val isSuspended = courierSignalRService.isCourierSuspended.asLiveData()

    init {
        reconnectSocket()
    }

    private fun reconnectSocket() {
        courierSignalRService.reconnect()
        viewModelScope.launch {
            socketConnectionUseCase.connectSocket(Dispatchers.IO)
        }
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

        courierSignalRService.stopSocket()
    }


}