package com.mnasat.nashmi.courier.revamp.order.order_details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.model.order_details.OrderDetailsResponse
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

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