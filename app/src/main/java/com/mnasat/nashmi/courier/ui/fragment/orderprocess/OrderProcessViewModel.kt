package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.DRIVER_CANCEL_ORDER
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response


class OrderProcessViewModel : ViewModel() {
    val TAG = OrderProcessViewModel::class.java.simpleName

    var orderProcessRepo = OrderProcessRepo()


    private var myJob: Job? = null
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    var rateStatusCode = MutableLiveData<Int>()


    @SuppressLint("StaticFieldLeak")
    val mSocketService = SignalRService.instance


    fun invokeUpdateOrderStatus(event: String, updateOrderStatusModel: UpdateOrderStatusModel) {
        mSocketService?.sendMessage(event, updateOrderStatusModel)
        Log.d("OrderProcessViewModel", "" + event)
    }

    fun socketInvoke(event: String, parameters: Any?){
        mSocketService?.sendMessage(event, parameters!!)

    }
    fun sendCancelReason(request: CancelOrderModel) {
        SignalRService.instance!!.sendMessage(DRIVER_CANCEL_ORDER, request)
    }


    fun rateUser(rateUserModel: RateUserModel) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderProcessRepo?.rateUser(rateUserModel, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    rateUserResponse = response.body() as RateUserResponse
                    observerRateResponse.postValue(rateUserResponse)
                    rateStatusCode.postValue(200)

                }

                override fun onFailure(response: Response<*>) {
                    if (response.body() != null) {
                        rateUserResponse = response.body() as RateUserResponse
                        observerRateResponse.postValue(rateUserResponse)

                    } else {
                        rateStatusCode.postValue(response.code())
                        if (response.code() != 401) {
                            observerRateResponse.postValue(rateUserResponse)
                        }
                    }
                    rateStatusCode.postValue(response.code())
                }

                override fun onFailure() {
                    rateStatusCode.postValue(500)
                }
            })
        }
    }


    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }


}