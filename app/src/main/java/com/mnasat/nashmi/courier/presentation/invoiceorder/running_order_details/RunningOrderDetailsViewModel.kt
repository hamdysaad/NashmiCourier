package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details

import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.running_order_details.GetOrderDetailsUseCase
import com.shgardi.basecore.presentation.bases.BaseEvent
import com.shgardi.basecore.presentation.bases.BaseViewModel2
import com.shgardi.network.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject

@HiltViewModel
class RunningOrderDetailsViewModel @Inject constructor(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    val runningOrders: RunningOrders

) : BaseViewModel2<RunningOrderDetailsUiState, BaseEvent>() {


    fun loadOrderDetails(orderId: String?) {
        launchInViewModelScope {
            if (orderId.isNullOrEmpty()) {
                triggerErrorState("Invalid order id")
                return@launchInViewModelScope
            }
            getOrderDetailsUseCase.invokeFlow(orderId).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        if (it.data != null) triggerUiState(RunningOrderDetailsUiState(it.data!!))
                        else triggerErrorState(null)
                    }
                    else -> triggerErrorState(it.message)
                }
            }
        }
    }

    override fun state(): Flow<RunningOrderDetailsUiState> {
        return state.filterIsInstance()
    }

}