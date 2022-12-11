package com.mnasat.nashmi.courier.presentation.home.main

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.domain.usecaes.rate.GetLastUnratedOrderUseCase
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.responses.RateUserResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.basecore.data.UserType
import com.shgardi.network.NetworkResource
import com.shgardi.socket.usecases.SocketConnectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val courierSignalRService: CourierSocket,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val lastUnratedOrderUseCase: GetLastUnratedOrderUseCase
) : ViewModel() {

    var driverStateResponse = GetDriverOrderStatesResponse()
    var mLDDriverStateResponse = MutableLiveData<GetDriverOrderStatesResponse?>()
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

    private fun reconnectSocket() {
        viewModelScope.launch {
            socketConnectionUseCase.connect(Dispatchers.IO).collect {}
        }
    }


    fun getDriverStates(orderId: String) {
//        myJob = CoroutineScope(Dispatchers.IO).launch {
//            mainActivityRepo.getDriverStates(orderId, object : ResponseListener {
//                override fun onSuccess(response: Response<*>) {
//                    driverStateResponse = response.body() as GetDriverOrderStatesResponse
//                    mLDDriverStateResponse.postValue(response.body() as GetDriverOrderStatesResponse?)
//                }
//
//                override fun onFailure(response: Response<*>) {
//                    error.postValue(response.code().toString())
//                    if (response.body() != null) {
//                        driverStateResponse = response.body() as GetDriverOrderStatesResponse
//                        mLDDriverStateResponse.postValue(driverStateResponse)
//                    }
//                }
//
//                override fun onFailure() {
//                }
//            })
//        }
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

    fun initDriverStatus() {
        viewModelScope.launch {
            getDriverStatusUseCase.loadDriverStatus()
        }
    }

}