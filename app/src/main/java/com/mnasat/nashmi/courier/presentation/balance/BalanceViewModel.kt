package com.mnasat.nashmi.courier.presentation.balance

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersPerDayResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersPerYearResponse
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
    var orderPerYearResponseGet: GetOrdersPerYearResponse? = null
    var orderPerDayResponseGet: GetOrdersPerDayResponse? = null
    var orderPerYearResponseLiveData = MutableLiveData<GetOrdersPerYearResponse>()
    var orderPerWeekResponseLiveData = MutableLiveData<GetOrdersPerYearResponse>()
    var orderPerDayResponseLiveData = MutableLiveData<GetOrdersPerDayResponse>()
    var statusCode = MutableLiveData<Int>()
    var responseMessage = MutableLiveData<String>()
    var totalProfit = MutableLiveData<String>()

    fun getOrdersPerYear(currentYear : String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            repo?.getOrdersPerYear(currentYear, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderPerYearResponseGet = response.body() as GetOrdersPerYearResponse
                    if (orderPerYearResponseGet != null) {
                        orderPerYearResponseLiveData.postValue(orderPerYearResponseGet)
                        statusCode.postValue(200)
                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    orderPerYearResponseGet = response.body() as GetOrdersPerYearResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerYearResponseGet!!.message)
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
                   val orderPerYearResponse = response.body() as GetOrdersPerYearResponse
                    if (orderPerYearResponse != null) {
                        orderPerWeekResponseLiveData.postValue(orderPerYearResponse)
                        statusCode.postValue(200)
                        var profit = 0.0
                        for (i in 0 until orderPerYearResponse.response?.size!!){

                            profit += orderPerYearResponse.response!![i].profits!!
                           /* if (i == orderPerYearResponse.response.size-1) {
                                profit += orderPerYearResponse.response[i].profits

                            }*/
                        }
                        totalProfit.postValue(profit.toString())

                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    val  orderPerYearResponse = response.body() as GetOrdersPerYearResponse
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
                    orderPerDayResponseGet = response.body() as GetOrdersPerDayResponse
                    if (orderPerDayResponseGet != null) {
                        orderPerDayResponseLiveData.postValue(orderPerDayResponseGet)
                        statusCode.postValue(200)
                    }
                }
                override fun onFailure(response: Response<*>) {
                    statusCode.postValue(response.code())
                    orderPerDayResponseGet = response.body() as GetOrdersPerDayResponse
                    if (response.code() != 401){
                        responseMessage.postValue(orderPerDayResponseGet!!.message)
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