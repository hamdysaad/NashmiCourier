package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.microsoft.signalr.Action
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.SignalRService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import com.mnasat.nashmi.courier.utilis.DISALLOWED_OPERATION
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response


class OrderProcessViewModel : ViewModel() {
    val TAG = OrderProcessViewModel::class.java.simpleName

    var isOrderCanceled = MutableLiveData<Boolean>()
    var isStoreCanceled = MutableLiveData<Boolean>()
    var MLDOrderStatusResponse = MutableLiveData<GetOrderStatusResponse>()
    var getOrderStatusResponse: GetOrderStatusResponse? = null
    var orderProcessRepo = OrderProcessRepo()
    val orderStatusResponse = MutableLiveData<JsonObject>()
    val ordersHitMapResponse = MutableLiveData<JsonObject>()
    val invoiceIssuedResponse = MutableLiveData<JsonObject>()
    val invoiceIssuedUpdatedResponse = MutableLiveData<JsonObject>()
    val receiveMessageResponse = MutableLiveData<Boolean>()
    val closeOrderBySystemResponse = MutableLiveData<Boolean>()


    private var myJob: Job? = null
    var observerRateResponse = MutableLiveData<RateUserResponse>()
    private var rateUserResponse: RateUserResponse? = null
    var rateStatusCode = MutableLiveData<Int>()
    val socketErrorType = MutableLiveData<Int>()
    val issueInvoicePriceLiveData = MutableLiveData<String>()


    @SuppressLint("StaticFieldLeak")
    val mSocketService = SignalRService.instance
    var step = MutableLiveData<Int>()
    var counter = 1

    fun sendMessage(event: String, updateOrderStatusModel: UpdateOrderStatusModel) {
        mSocketService?.sendMessage(event, updateOrderStatusModel)
        Log.d("OrderProcessViewModel", "" + event)
    }

    fun listenOrderStatus() {
        mSocketService?.subscribe(ORDER_STATUS_UPDATED, Action1  {
            orderStatusResponse.postValue(it)
        })
    }

    fun listenOrdersHitMap() {
        mSocketService?.subscribe(ORDERS_HIT_MAP, Action1  {
            ordersHitMapResponse.postValue(it)
        })
    }


    fun listenReceiveMessage() {
        mSocketService?.subscribeAction1Object(RECEIVE_MESSAGE, Action1  {
            receiveMessageResponse.postValue(true)
        })
    }

    fun listenInvoiceIssued() {
        mSocketService?.subscribe(INVOICE_ISSUED, Action1  {
            invoiceIssuedResponse.postValue(it)
        })
    }

    fun listenInvoiceIssuedUpdated() {
        mSocketService?.subscribe(INVOICE_ISSUED_UPDATED, Action1  {
            invoiceIssuedUpdatedResponse.postValue(it)
        })
    }

    fun getOrderStatus() {
        getOrderStatusResponse = orderProcessRepo.getOrderStatus()
        if (getOrderStatusResponse != null) {
            MLDOrderStatusResponse.postValue(getOrderStatusResponse)
        }
    }


    fun listenCloseOrderBySystem() {
        mSocketService?.subscribeAction1Object(CLOSE_ORDER_BY_SYSTEM, Action1  {
            Log.d(TAG, "Socket Order closed by system")
            closeOrderBySystemResponse.postValue(true)
        })
    }


    fun listenOrderReassignedBySupport() {
        mSocketService?.subscribeAction1Object(ORDER_REASSIGNED_BY_SUPPORT, Action1  {
            Log.d(TAG, "Order closed by support")
            closeOrderBySystemResponse.postValue(true)
        })
    }


    fun updateDriverLocation(event: String, driverLocation: SendDriverLocationModel) {
        mSocketService?.sendMessage(event, driverLocation)
    }

    fun issueInvoicePrice(price: String) {
        issueInvoicePriceLiveData.postValue(price)
    }


    fun listenToOrderCanceled() {
        SignalRService.instance?.subscribe(ORDERED_CANCELED, Action1  {
            if (it!= null) {
                isOrderCanceled.postValue(true)
            }
        })
    }

    fun listenToStoreCanceled() {
        SignalRService.instance?.subscribe(STORE_ORDER_CANCELED, Action1  {
            if (it!= null) {
                isStoreCanceled.postValue(true)
            }
        })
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




    fun subscribeSocketError() {
        mSocketService?.subscribe(SOCKET_ERROR, Action1  {
                val errorType = it.get("errorType").asInt
                val message = it.get("message").asString
                Log.e(TAG, "errorType=$errorType")
                Log.e(TAG, "message=$message")
                if (errorType == DISALLOWED_OPERATION) {
                    socketErrorType.postValue(errorType)
            }
        })
    }

    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }


}