package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.lifecycle.*
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.SetDriverConnectionStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrdersQueueUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class OrderPanelViewModel @Inject constructor(
    val repo: HitMapRepository,
    val courierSignalRService: CourierSocket,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val ordersQueue: OrdersQueue,
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase,
) : ViewModel() {


    val errorMessage = MutableLiveData<String>()
    val driverStatusStatus = getDriverStatusUseCase.driverStatusState
    val orderPanelState = ordersQueue.orderPanelState

    init {
        initOrderPanelUiState()
    }

    private fun initOrderPanelUiState() {
        viewModelScope.launch {
            ordersQueue.initOrderPanelUiState()
        }
    }

    @Synchronized
    fun changeDriverStatus(isOn: Boolean) = flow {
            viewModelScope.launch {
                Timber.e("changeDriverStatus $isOn")
                emit(NetworkResource.loading())
                val result = setDriverConnectionStatus.invoke(ChangeDriverStatusModel(isOn))
                getDriverStatusUseCase.refresh()
                refresh()
                emit(result.map { isOn })
            }
    }

    fun refresh() {
        initOrderPanelUiState()
    }


    fun onFilterChange(filterType: Int) {
        ordersQueue.onFilterChange(filterType)
    }
}