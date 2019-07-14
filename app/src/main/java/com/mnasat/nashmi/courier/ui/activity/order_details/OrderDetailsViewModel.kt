package com.mnasat.nashmi.courier.ui.activity.order_details

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonResponse
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import com.mnasat.nashmi.courier.model.order_details.OrderDetailsResponse
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersRepo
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
    var observeResponseMessage = MutableLiveData<String>()


    fun getOrdersDetails(orderId : String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderDetailsRepo?.getOrdersDetails(orderId,object : ResponseListener {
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
                    if (response.code() != 401){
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