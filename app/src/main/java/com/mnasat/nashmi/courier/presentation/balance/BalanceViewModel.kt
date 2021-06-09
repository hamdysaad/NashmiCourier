package com.mnasat.nashmi.courier.presentation.balance

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.model.orders_per_day.OrdersPerDayResponse
import com.mnasat.nashmi.courier.model.orders_per_year.OrdersPerYearResponse
import com.mnasat.nashmi.courier.data.source.repositries.BalanceRepo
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
    var orderPerDayResponse: OrdersPerDayResponse? = null
    var orderPerYearResponseLiveData = MutableLiveData<OrdersPerYearResponse>()
    var orderPerWeekResponseLiveData = MutableLiveData<OrdersPerYearResponse>()
    var orderPerDayResponseLiveData = MutableLiveData<OrdersPerDayResponse>()
    var statusCode = MutableLiveData<Int>()
    var responseMessage = MutableLiveData<String>()
    var totalProfit = MutableLiveData<String>()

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
                   val orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (orderPerYearResponse != null) {
                        orderPerWeekResponseLiveData.postValue(orderPerYearResponse)
                        statusCode.postValue(200)
                        var profit = 0.0
                        for (i in 0 until orderPerYearResponse.response.size){

                            profit += orderPerYearResponse.response[i].profits
                           /* if (i == orderPerYearResponse.response.size-1) {
                                profit += orderPerYearResponse.response[i].profits

                            }*/
                        }
                        totalProfit.postValue(profit.toString())

                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    val  orderPerYearResponse = response.body() as OrdersPerYearResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerYearResponse.message)
                    }
                }
                override fun onFailure() {
                    statusCode.postValue(500)
                }

            })
        }
    }


    fun getOrdersPerDay(createdAt : String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            repo?.getOrdersPerDay(createdAt, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderPerDayResponse = response.body() as OrdersPerDayResponse
                    if (orderPerDayResponse != null) {
                        orderPerDayResponseLiveData.postValue(orderPerDayResponse)
                        statusCode.postValue(200)
                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    orderPerDayResponse = response.body() as OrdersPerDayResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerDayResponse!!.message)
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