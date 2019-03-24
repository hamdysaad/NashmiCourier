package com.mnasat.nashmi.courier.ui.fragment.orderprocess

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import org.json.JSONObject


class OrderProcessViewModel : ViewModel() {

    val mSocketService = CustomLocationTestService.instance
    val socketResponse = MutableLiveData<JSONObject>()

    fun sendMessage(event: String, request: Request) {
        mSocketService?.sendMessage(event, request)
    }

    fun subscribeMessage(event: String) {
        val receiveMessageListner = HubEventListener {
            val jsonData = it!!.arguments[0]
            val jsonObject: JSONObject = JSONObject(jsonData.asString)
            socketResponse.postValue(jsonObject)
        }
        mSocketService!!.subscribe(event, receiveMessageListner)
    }

}