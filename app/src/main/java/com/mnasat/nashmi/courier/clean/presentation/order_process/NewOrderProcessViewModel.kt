package com.mnasat.nashmi.courier.clean.presentation.order_process

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.clean.domain.useCases.CancelOrderUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class NewOrderProcessViewModel(
    private val getOrderDetailsUseCase: GetOrderDetailsUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase
) : ViewModel() {
    val orderModelLD = MutableLiveData<OrderModel?>()

    fun getOrderDetails(orderId: String?) {
        getOrderDetailsUseCase.invoke(orderId = orderId) {
            orderModelLD.value = it
        }
    }

    fun cancelOrderBySocket(model: CancelOrderModel) = cancelOrderUseCase(model)
}