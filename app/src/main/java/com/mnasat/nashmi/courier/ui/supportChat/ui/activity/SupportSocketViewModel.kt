package com.mnasat.nashmi.courier.ui.supportChat.ui.activity

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.ui.supportChat.model.SendMessageRequest
import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener

class SupportSocketViewModel : ViewModel() {

    val receivedMessage = MutableLiveData<JsonObject>()
    val closedSession = MutableLiveData<String>()


    fun listenReceiveMessage() {
        SupportChatSocketService.instance!!.subscribe(SUPPORT_RECEIVE_MESSAGE, HubEventListener {
            val responseObject: JsonObject? = it!!.arguments[0].asJsonObject
            receivedMessage.postValue(responseObject)
        })
    }

    fun sendMessage(request: SendMessageRequest) {
        request.connectionId = SupportChatSocketService.connectionId
//        if (OrderStatePrefs.hasOrder()) {
            request.orderId = FastSave.getInstance().getString(ORDER_ID,"")
            request.orderNumber = FastSave.getInstance().getString(ORDER_NUMBER,"")
//        }
        SupportChatSocketService.instance?.sendMessage(SUPPORT_SEND_MESSAGE, request)
    }


    fun listenCloseSession() {
        SupportChatSocketService.instance!!.subscribe(SUPPORT_CLOSE_MESSAGE, HubEventListener {
            val responseObject: JsonObject? = it!!.arguments[0].asJsonObject
            val sessionId = responseObject!!.get("id").asString
            closedSession.postValue(sessionId)
        })
    }
}