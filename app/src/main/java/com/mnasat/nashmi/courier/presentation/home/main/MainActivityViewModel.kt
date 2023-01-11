package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.basecore.data.UserType
import com.shgardi.rating.domain.usecase.GetLastUnratedOrderUseCase
import com.shgardi.rating.presentation.rate.UnratedOrderModel
import com.shgardi.socket.usecases.SocketConnectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val courierSignalRService: CourierSocket,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val lastUnratedOrderUseCase: GetLastUnratedOrderUseCase
) : ViewModel() {

    var driverStateResponse = GetDriverOrderStatesResponse()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var rateStatusCode = MutableLiveData<Int>()
    var observerRateResponse = MutableLiveData<RateUserResponse?>()
    private var rateUserResponse: RateUserResponse? = null
    val error: MutableLiveData<String> = MutableLiveData()
    val driverStatusState = getDriverStatusUseCase.driverStatusState

    private var myJob: Job? = null

    init {
        reconnectSocket()
        initDriverStatus()
    }


    fun getDriverStatusUseCase() = getDriverStatusUseCase

    private fun reconnectSocket() {
        viewModelScope.launch {
            socketConnectionUseCase.connect(Dispatchers.IO).collect {}
        }
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()

        socketConnectionUseCase.disConnect()
        courierSignalRService.stopSocket()
    }


    fun checkLastUnratedOrder(onSuccess: (UnratedOrderModel) -> Unit) {
        viewModelScope.launch {
            lastUnratedOrderUseCase.invoke(UserType.DRIVER.typeId)?.let {
                onSuccess.invoke(it)
            }
        }
    }

    private fun initDriverStatus() {
        viewModelScope.launch {
            getDriverStatusUseCase.invoke()
        }
    }

    fun onDriverStatusChagedListener(listener: OnDriverStatusListener) {
        getDriverStatusUseCase.onDriverStatusListener = listener

    }

}