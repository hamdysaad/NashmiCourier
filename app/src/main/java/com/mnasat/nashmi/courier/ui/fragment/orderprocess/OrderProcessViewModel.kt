package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.annotation.SuppressLint
import android.arch.lifecycle.LiveData
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.socket.ORDER_STATUS_UPDATED
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import org.json.JSONObject


class OrderProcessViewModel : ViewModel() {

    var MLDOrderStatusResponse = MutableLiveData<GetOrderStatusResponse>()
    var getOrderStatusResponse : GetOrderStatusResponse? = null
    var orderProcessRepo = OrderProcessRepo()
    val orderStatusResponse = MutableLiveData<JsonObject>()

    @SuppressLint("StaticFieldLeak")
    val mSocketService = CustomLocationTestService.instance
    var step = MutableLiveData<Int>()
    var counter = 1

    fun sendMessage(event: String, updateOrderStatusModel: UpdateOrderStatusModel) {
        if (counter <= 4) {
            ++counter
            mSocketService?.sendMessage(event, updateOrderStatusModel)
//            step.value = counter
            Log.d("OrderProcessViewModel", "" + event)
        }
    }

    fun listenOrderStatus() {
        mSocketService?.subscribe(ORDER_STATUS_UPDATED, HubEventListener {
            val statusObject: JsonObject? = it!!.arguments[0].asJsonObject
            orderStatusResponse.postValue(statusObject!!)
        })
    }

    fun getOrderStatus(){
        getOrderStatusResponse = orderProcessRepo.getOrderStatus()
        if (getOrderStatusResponse !=null){
            MLDOrderStatusResponse.postValue(getOrderStatusResponse)
        }
    }




}