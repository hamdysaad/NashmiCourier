package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder.GetHistoryOrderDetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryOrderDetailsViewModel(
    private val getHistoryOrderDetailsUseCase: GetHistoryOrderDetailsUseCase,
    private val wrapper: ResourcesWrapper
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryOrderDetailsUiState())
    val state: StateFlow<HistoryOrderDetailsUiState> = _state.asStateFlow()

    fun getOrderDetails(orderId: String) {
        _state.value = HistoryOrderDetailsUiState(isLoading = true)
        viewModelScope.launch {
            getHistoryOrderDetailsUseCase.invoke(orderId).collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        _state.value = HistoryOrderDetailsUiState(order = it.data)
                    }
                    Status.ERROR -> {
                        _state.value = HistoryOrderDetailsUiState(
                            isError = true,
                            errorMessage = it.getErrorMessage(wrapper)
                        )
                    }
                }
            }
        }
    }

    fun prepareUnRatedOrderModel(): UnratedOrderModel {
        val orderState = state.value
        return UnratedOrderModel(
            orderId = orderState.order!!.orderId,
            orderNumber = orderState.order.orderNumber,
            orderType = orderState.order.orderType,
            raterUserType = UserType.DRIVER,
            user = UnratedOrderModel.User(
                id = orderState.order.user.id,
                userType = UserType.USER,
                raterUserType = UserType.DRIVER,
                name = orderState.order.user.name ?: "",
                image = orderState.order.user.imageName
            )
        )
    }

}