package com.mnasat.nashmi.courier.ui.activity.order_details

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.IntegrationSettings
import com.mnasat.nashmi.courier.model.order_details.OrderDetailsResponse
import com.mnasat.nashmi.courier.model.settingsResponse.SettingsResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessRepo
import com.mnasat.nashmi.courier.ui.activity.main.ResponseListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Response

class OrderDetailsViewModel : ViewModel() {
    private var myJob: Job? = null
    private var orderDetailsRepo = OrderDetailsRepo().instance
    var orderProcessRepo = OrderProcessRepo()
    var suggestStatusCode = MutableLiveData<Int>()
    var orderDetailsResponse: OrderDetailsResponse? = null
    var observedOrderDetailsResponse = MutableLiveData<OrderDetailsResponse>()
    var oldOrderDetailsLiveData = MutableLiveData<com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails>()
    var oldOrderDetailsError = MutableLiveData<String>()
    var observeResponseMessage = MutableLiveData<String>()
    val settingsLiveData = MutableLiveData<SettingsResponse>()
    val settingsError = MutableLiveData<Int>()

    fun getSettings(storeId: String, integrationType: Int = IntegrationSettings.CourierFixedDeliveryFees) {
        viewModelScope.launch {
            when (val response = orderProcessRepo.getSettings(storeId, integrationType)) {
                is APICallResult.Success<*> ->
                    settingsLiveData.postValue(response.data as SettingsResponse)

                is APICallResult.Error<*> ->
                    settingsError.postValue(response.toErrorMessage())
            }

        }
    }

    fun getOldOrdersDetails(orderId: String) {

        viewModelScope.launch {
            when (val response = orderDetailsRepo?.getOldOrdersDetails(orderId)) {
                is APICallResult.Success<*> -> {
                    oldOrderDetailsLiveData.postValue(response.data as com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails)
                }

                is APICallResult.Error<*> -> {
                    oldOrderDetailsError.postValue(response.toErrorMessage().toString())
                }
            }
        }
    }


    fun getOrdersDetails(orderId: String) {
        myJob = CoroutineScope(Dispatchers.IO).launch {
            orderDetailsRepo?.getOrdersDetails(orderId, object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    orderDetailsResponse = response.body() as OrderDetailsResponse
                    if (orderDetailsResponse != null) {
                        observedOrderDetailsResponse.postValue(orderDetailsResponse)
                        suggestStatusCode.postValue(200)
                    }
                }

                override fun onFailure(response: Response<*>) {
                    suggestStatusCode.postValue(response.code())
                    orderDetailsResponse = response.body() as OrderDetailsResponse
                    if (response.code() != 401) {
                        observeResponseMessage.postValue(orderDetailsResponse!!.message)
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

    fun isInvoiseIssued(): Boolean  = orderDetailsResponse?.response?.order?.price  ?: 0.0 > 0

}