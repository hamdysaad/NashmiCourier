package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.basecore.data.UserType
import com.shgardi.network.NetworkResource
import com.shgardi.rating.domain.usecase.GetLastUnratedOrderUseCase
import com.shgardi.rating.presentation.rate.UnratedOrderModel
import com.shgardi.socket.usecases.SocketConnectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import shgardi.order.chat.group.domain.GetOrderDetailsForDriverUseCase
import shgardi.order.chat.group.domain.GetOrderDetailsUseCase
import shgardi.order.chat.group.presentation.ChatInfo
import shgardi.order.chat.support.data.socket.ChatSupportSocketConnection
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val chatSupportSocketConnection: ChatSupportSocketConnection,
    private val lastUnratedOrderUseCase: GetLastUnratedOrderUseCase,
    private val runningOrders: RunningOrders,
    private val getOrderDetailsUseCase: GetOrderDetailsForDriverUseCase,
    private val getUserProfileUseCase: com.shgardi.auth.domain.profile.GetUserProfileUseCase
) : ViewModel() {
    var rateStatusCode = MutableLiveData<Int>()
    val error: MutableLiveData<String> = MutableLiveData()
    val driverStatusState = getDriverStatusUseCase.driverStatusState

    var unTempSuspendDialogShowing = getDriverStatusUseCase.unTempSuspendDialogShowing


    init {
        reconnectSocket()
        initDriverStatus()
        initRunningOrders()
    }

    private fun initRunningOrders() {
        runningOrders.init()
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
        socketConnectionUseCase.disConnect()
        chatSupportSocketConnection.disConnect()
    }

    fun getChatInfoByOrderId(orderId: String?) = flow {
        orderId ?: return@flow
        val chatInfo = getOrderDetailsUseCase.invokeAsync(orderId).map {
            val driverInfo = it?.response?.order?.buyerInfo ?: return@map null
            val profileData = getUserProfileUseCase.getLocaleUserProfileAsync()
            val senderName = profileData.name ?: ""
            val receiverName = driverInfo.fullName ?: ""
            val receiverPhone = driverInfo.phoneNumber ?: ""
            val receiverLocation = null
            ChatInfo(
                senderName = senderName,
                receiverName = receiverName,
                receiverPhone = receiverPhone,
                receiverLocation = receiverLocation
            )
        }
        emit(chatInfo)
    }
}