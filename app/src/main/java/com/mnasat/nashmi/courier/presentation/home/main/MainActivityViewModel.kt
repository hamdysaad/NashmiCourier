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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import shgardi.order.chat.support.data.socket.ChatSupportSocketConnection
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val courierSignalRService: CourierSocket,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val chatSupportSocketConnection: ChatSupportSocketConnection,
    private val lastUnratedOrderUseCase: GetLastUnratedOrderUseCase
) : ViewModel() {

    var driverStateResponse = GetDriverOrderStatesResponse()
    var isDriverHasOrderLiveData = MutableLiveData<GetDriverOrderStatesResponse>()
    var rateStatusCode = MutableLiveData<Int>()
    var observerRateResponse = MutableLiveData<RateUserResponse?>()
    private var rateUserResponse: RateUserResponse? = null
    val error: MutableLiveData<String> = MutableLiveData()
    val driverStatusState = getDriverStatusUseCase.driverStatusState

    var unTempSuspendDialogShowing = getDriverStatusUseCase.unTempSuspendDialogShowing

    private var myJob: Job? = null

    init {
        reconnectSocket()
        initDriverStatus()
    }

    private fun reconnectSocket() {
        socketConnectionUseCase.initSocketConnection()
        chatSupportSocketConnection.initSocketConnection()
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
            getDriverStatusUseCase.refresh()
        }
    }

    override fun onCleared() {
        super.onCleared()
        socketConnectionUseCase.stopForegroundService()
        socketConnectionUseCase.disConnect()
        chatSupportSocketConnection.disConnect()
    }
}