package com.mnasat.nashmi.courier.clean.presentation.order_process

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.clean.domain.useCases.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class NewOrderProcessViewModel(private val getOrderDetailsUseCase: GetOrderDetailsUseCase): ViewModel() {
    val orderModelLD = MutableLiveData<OrderModel?>()

    fun getOrderDetails(orderId: String?){
        getOrderDetailsUseCase.invoke(orderId = orderId){
            orderModelLD.value = it
        }
    }
}