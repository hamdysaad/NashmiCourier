package com.mnasat.nashmi.courier.ui.fragment.suggest_complain

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.complains.ComplainsResponse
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
    var complainResponse :ComplainsResponse? = null

    fun sendComplain(complainsModel: ComplainsModel) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            helpRepo?.sendComplain(complainsModel, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    suggestStatusCode.postValue(200)
                    suggestResponse.postValue(response.body() as ComplainsResponse)
                }
                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    suggestResponse.postValue(response.body() as ComplainsResponse)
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
                    if (complainResponse !=null) {
                        suggestResponse.postValue(response.body() as ComplainsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    complainResponse = response.body() as ComplainsResponse
                    if (complainResponse !=null) {
                        suggestStatusCode.postValue(response.code())
                        suggestResponse.postValue(complainResponse)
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