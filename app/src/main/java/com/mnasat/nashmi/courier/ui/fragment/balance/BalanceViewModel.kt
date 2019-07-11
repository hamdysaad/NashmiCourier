package com.mnasat.nashmi.courier.ui.fragment.balance

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.orders_per_year.OrdersPerYearResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class BalanceViewModel : ViewModel(){
    val TAG = BalanceViewModel::class.java.simpleName
    private var myJob: Job? = null
    var repo = BalanceRepo().instance
    var orderPerYearResponse: OrdersPerYearResponse? = null
    var orderPerYearResponseLiveData = MutableLiveData<OrdersPerYearResponse>()
    var statusCode = MutableLiveData<Int>()
    var responseMessage = MutableLiveData<String>()

    fun getOrdersPerYear(currentYear : String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            repo?.getOrdersPerYear(currentYear, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (orderPerYearResponse != null) {
                        orderPerYearResponseLiveData.postValue(orderPerYearResponse)
                        statusCode.postValue(200)
                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerYearResponse!!.message)
                    }
                }
                override fun onFailure() {
                    statusCode.postValue(500)
                }

            })
        }
    }



    fun getOrdersPerWeek(dateFrom : String, dateTo : String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            repo?.getOrdersPerWeek(dateFrom,dateTo, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (orderPerYearResponse != null) {
                        orderPerYearResponseLiveData.postValue(orderPerYearResponse)
                        statusCode.postValue(200)
                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerYearResponse!!.message)
                    }
                }
                override fun onFailure() {
                    statusCode.postValue(500)
                }

            })
        }
    }


    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}