package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.annotation.SuppressLint
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import org.json.JSONObject


class OrderProcessViewModel : ViewModel() {

    @SuppressLint("StaticFieldLeak")
    val mSocketService = CustomLocationTestService.instance
    var step = MutableLiveData<Int>()
    var counter = 2

    fun sendMessage(event: String, updateOrderStatusModel: UpdateOrderStatusModel) {
        if (counter <= 4) {
            ++counter
            mSocketService?.sendMessage(event, updateOrderStatusModel)
            step.value = counter
            Log.d("OrderProcessViewModel", "" + event)
        }

    }

}