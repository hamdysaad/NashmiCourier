package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder.GetHistoryOrderDetailsUseCase
import com.mnasat.nashmi.courier.presentation.rate.OrderMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryOrderDetailsViewModel @Inject constructor(
    private val getHistoryOrderDetailsUseCase: GetHistoryOrderDetailsUseCase,
    private val wrapper: ResourcesWrapper
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryOrderDetailsUiState())
    val state: StateFlow<HistoryOrderDetailsUiState> = _state.asStateFlow()

    fun getOrderDetails(orderId: String) {
        _state.value = HistoryOrderDetailsUiState(isLoading = true)
        viewModelScope.launch {
            getHistoryOrderDetailsUseCase.invoke(orderId).collect {
                when (it?.status) {
                    Status.SUCCESS -> {
                        _state.value = HistoryOrderDetailsUiState(order = it.data)
                    }
                    Status.ERROR -> {
                        _state.value = HistoryOrderDetailsUiState(
                            isError = true,
                            errorMessage = it.getErrorMessage(wrapper)
                        )
                    }
                    else -> {}
                }
            }
        }
    }

    fun prepareUnRatedOrderModel(): UnratedOrderModel? {
        val orderState = state.value.order
        return if (orderState!=null)
            OrderMapper.mapOrderStateToUnratedOrderModel(orderState)
        else
            null
    }

}