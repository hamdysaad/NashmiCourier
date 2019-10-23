package com.mnasat.nashmi.courier.ui.dialogs.cancel_order

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonResponse
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class CancellationReasonsViewModel : ViewModel() {
    private var myJob: Job? = null
    private var cancellationOrdersRepo = CancellationReasonsRepo().instance
    var suggestStatusCode = MutableLiveData<Int>()
    var cancellationReasonResponse: CancellationReasonResponse? = null
    var observedCancelReasonsResponse = MutableLiveData<CancellationReasonResponse>()
    var observeResponseMessage = MutableLiveData<String>()




    fun getCancellationReasons(orderType: Int) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            cancellationOrdersRepo?.cancellationReasons(orderType,object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    cancellationReasonResponse = response.body() as CancellationReasonResponse
                    if (cancellationReasonResponse != null) {
                        observedCancelReasonsResponse.postValue(cancellationReasonResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    cancellationReasonResponse = response.body() as CancellationReasonResponse
                    if (response.code() != 401){
                        observeResponseMessage.postValue(cancellationReasonResponse!!.message)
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