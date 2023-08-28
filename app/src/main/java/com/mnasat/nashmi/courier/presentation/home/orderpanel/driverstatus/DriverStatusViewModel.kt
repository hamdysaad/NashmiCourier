package com.mnasat.nashmi.courier.presentation.home.orderpanel.driverstatus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.SetDriverConnectionStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class DriverStatusViewModel @Inject constructor(
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val ordersQueue: OrdersQueue,
    ): ViewModel() {

    val driverStatus = getDriverStatusUseCase.driverStatusState


    @Synchronized
    fun changeDriverStatus(isOn: Boolean) = flow {
        Timber.e("changeDriverStatus $isOn")
        emit(NetworkResource.loading())
        val result = setDriverConnectionStatus.invoke(ChangeDriverStatusModel(isOn))
        getDriverStatusUseCase.refresh()
        refresh()
        emit(result.map { isOn })

    }

    private fun refresh() {
        viewModelScope.launch {
            ordersQueue.initOrderPanelUiState()
        }
    }
}