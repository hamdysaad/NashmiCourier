package com.mnasat.nashmi.courier.presentation.suggestcomplain

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.presentation.ResponseListener
import com.mnasat.nashmi.courier.model.complain_reasons.ComplainReasonsResponse
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.complains.ComplainsResponse
import com.mnasat.nashmi.courier.model.orders_id.GetOrdersIdResponse
import com.mnasat.nashmi.courier.data.source.repositries.SuggestAndComplainRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class SuggestAndComplainViewModel : ViewModel() {
    private var myJob: Job? = null
    private var helpRepo = SuggestAndComplainRepo().instance
    var suggestResponse = MutableLiveData<ComplainsResponse>()
    var suggestStatusCode = MutableLiveData<Int>()
    var complainResponse: ComplainsResponse? = null
    var ordersIdsResponse: GetOrdersIdResponse? = null
    var observedOrdersIdResponse = MutableLiveData<GetOrdersIdResponse>()
    var observeResponseMessage = MutableLiveData<String>()


    fun sendComplain(complainsModel: ComplainsModel) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.sendComplain(complainsModel, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    suggestResponse.postValue(response.body() as ComplainsResponse)
                }

                override fun onFailure(response: Response<*>) {
                    complainResponse = response.body() as ComplainsResponse
                    suggestStatusCode.postValue(response.code())
                    suggestResponse.postValue(response.body() as ComplainsResponse)
                    if (response.code() != 401){
                        observeResponseMessage.postValue(complainResponse!!.message)
                    }
                }

                override fun onFailure() {
                    suggestStatusCode.postValue(500)
                }
            })
        }
    }


    fun sendSuggest(complainsModel: ComplainsModel) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.sendSuggest(complainsModel, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    complainResponse = response.body() as ComplainsResponse
                    if (complainResponse != null) {
                        suggestResponse.postValue(response.body() as ComplainsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    complainResponse = response.body() as ComplainsResponse
                    if (complainResponse != null) {
                        suggestStatusCode.postValue(response.code())
                        suggestResponse.postValue(complainResponse)

                        if (response.code() != 401){
                            observeResponseMessage.postValue(complainResponse!!.message)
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


    var complainReasonsLiveData : LiveData<ComplainReasonsResponse> = helpRepo!!.complainReasonsLiveData
    fun getComplainReasonsList(orderType: Int){
        helpRepo!!.getComplainReasonsList(orderType)
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}