package com.mnasat.nashmi.courier.ui.activity.order_details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.order_details.OrderDetailsResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class OrderDetailsViewModel : ViewModel() {
    private var myJob: Job? = null
    private var orderDetailsRepo = OrderDetailsRepo().instance
    var suggestStatusCode = MutableLiveData<Int>()
    var orderDetailsResponse: OrderDetailsResponse? = null
    var observedOrderDetailsResponse = MutableLiveData<OrderDetailsResponse>()
    var oldOrderDetailsLiveData = MutableLiveData<com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails>()
    var oldOrderDetailsError = MutableLiveData<String>()
    var observeResponseMessage = MutableLiveData<String>()


    fun getOldOrdersDetails(orderId: String) {

        viewModelScope.launch {
            when (val response = orderDetailsRepo?.getOldOrdersDetails(orderId)) {
                is APICallResult.Success<*> -> {
                    oldOrderDetailsLiveData.postValue(response.data as com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails)
                }

                is APICallResult.Error<*> -> {
                    oldOrderDetailsError.postValue(response.toErrorMessage().toString())
                }
            }
        }
    }

//    fun getOldOrdersDetails(orderId: String) {
//        myJob = CoroutineScope(Dispatchers.IO).launch {
//            orderDetailsRepo?.getOldOrdersDetails(orderId, object : ResponseListener {
//                override fun onSuccess(response: Response<*>) {
//                }
//
//                override fun onFailure(response: Response<*>) {
//                    suggestStatusCode.postValue(response.code())
//                    oldOrderDetailsError.postValue((response.body() as OrderDetailsResponse)!!.message)
//
//                }
//
//                override fun onFailure() {
//                    suggestStatusCode.postValue(500)
//                }
//            })
//        }
//    }


    fun getOrdersDetails(orderId: String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderDetailsRepo?.getOrdersDetails(orderId, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderDetailsResponse = response.body() as OrderDetailsResponse
                    if (orderDetailsResponse != null) {
                        observedOrderDetailsResponse.postValue(orderDetailsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    orderDetailsResponse = response.body() as OrderDetailsResponse
                    if (response.code() != 401) {
                        observeResponseMessage.postValue(orderDetailsResponse!!.message)
                    }
                }

                override fun onFailure() {
                    suggestStatusCode.postValue(500)
                }
            })
        }
    }


    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}