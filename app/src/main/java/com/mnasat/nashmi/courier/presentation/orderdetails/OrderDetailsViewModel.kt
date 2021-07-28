package com.mnasat.nashmi.courier.presentation.orderdetails

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo

class OrderDetailsViewModel(val orderRepo: OrderRepo) : ViewModel() {



    val orderDetailsRequest = MutableLiveData<String>()

    val orderDetailsRes = Transformations.switchMap(orderDetailsRequest){
        orderRepo.callGerOrderDetails(it)
    }

    fun fetchOrder(orderId: String) {
        orderDetailsRequest.value = orderId
    }

    fun getOrderModel(): OrderModel? {
        return orderDetailsRes.value?.data
    }

}