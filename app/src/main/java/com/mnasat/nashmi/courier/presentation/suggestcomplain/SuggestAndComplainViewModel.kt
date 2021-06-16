package com.mnasat.nashmi.courier.presentation.suggestcomplain

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainReasonsResponse
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainsResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersIdResponse
import com.mnasat.nashmi.courier.data.source.repositries.SuggestAndComplainRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class SuggestAndComplainViewModel : ViewModel() {
    private var myJob: Job? = null
    private var helpRepo = SuggestAndComplainRepo().instance
    var suggestResponse = MutableLiveData<GetComplainsResponse>()
    var suggestStatusCode = MutableLiveData<Int>()
    var complainResponseGet: GetComplainsResponse? = null
    var ordersIdsResponse: GetOrdersIdResponse? = null
    var observedOrdersIdResponse = MutableLiveData<GetOrdersIdResponse>()
    var observeResponseMessage = MutableLiveData<String>()


    fun sendComplain(complainsRequest: ComplainsRequest) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.sendComplain(complainsRequest, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    suggestResponse.postValue(response.body() as GetComplainsResponse)
                }

                override fun onFailure(response: Response<*>) {
                    complainResponseGet = response.body() as GetComplainsResponse
                    suggestStatusCode.postValue(response.code())
                    suggestResponse.postValue(response.body() as GetComplainsResponse)
                    if (response.code() != 401){
                        observeResponseMessage.postValue(complainResponseGet!!.message)
                    }
                }

                override fun onFailure() {
                    suggestStatusCode.postValue(500)
                }
            })
        }
    }


    fun sendSuggest(complainsRequest: ComplainsRequest) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.sendSuggest(complainsRequest, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    complainResponseGet = response.body() as GetComplainsResponse
                    if (complainResponseGet != null) {
                        suggestResponse.postValue(response.body() as GetComplainsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    complainResponseGet = response.body() as GetComplainsResponse
                    if (complainResponseGet != null) {
                        suggestStatusCode.postValue(response.code())
                        suggestResponse.postValue(complainResponseGet)

                        if (response.code() != 401){
                            observeResponseMessage.postValue(complainResponseGet!!.message)
                        }
                    }
                }

                override fun onFailure() {
                    suggestStatusCode.postValue(500)
                }
            })


        }
    }


    fun getOrdersIds() {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.getOrdersIds(object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    ordersIdsResponse = response.body() as GetOrdersIdResponse
                    if (ordersIdsResponse != null) {
                        observedOrdersIdResponse.postValue(ordersIdsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    ordersIdsResponse = response.body() as GetOrdersIdResponse
                    if (response.code() != 401){
                        observeResponseMessage.postValue(ordersIdsResponse!!.message)
                    }
                }

                override fun onFailure() {
                    suggestStatusCode.postValue(500)
                }
            })


        }
    }


    var getComplainReasonsLiveData : LiveData<GetComplainReasonsResponse> = helpRepo!!.getComplainReasonsLiveData
    fun getComplainReasonsList(orderType: Int){
        helpRepo!!.getComplainReasonsList(orderType)
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}