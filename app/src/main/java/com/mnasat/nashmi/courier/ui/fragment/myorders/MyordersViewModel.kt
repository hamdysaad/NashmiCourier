package com.mnasat.nashmi.courier.ui.fragment.myorders

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonResponse
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class MyOrdersViewModel : ViewModel() {
    private var myJob: Job? = null
    private var myOrdersRepo = MyOrdersRepo().instance
    var suggestStatusCode = MutableLiveData<Int>()
    var myOrdersResponse: MyOrdersResponse? = null
    var observedMyordersResponse = MutableLiveData<MyOrdersResponse>()
    var observeResponseMessage = MutableLiveData<String>()




    fun getMyOrders() {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            myOrdersRepo?.getMyOrders(object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    myOrdersResponse = response.body() as MyOrdersResponse
                    if (myOrdersResponse != null) {
                        observedMyordersResponse.postValue(myOrdersResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    myOrdersResponse = response.body() as MyOrdersResponse
                    if (response.code() != 401){
                        observeResponseMessage.postValue(myOrdersResponse!!.message)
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