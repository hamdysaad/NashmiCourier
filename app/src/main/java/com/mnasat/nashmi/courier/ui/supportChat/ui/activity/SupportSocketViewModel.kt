package com.mnasat.nashmi.courier.ui.supportChat.ui.activity

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.ui.supportChat.model.SendMessageRequest
import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService



class SupportSocketViewModel : ViewModel() {

    val receivedMessage = MutableLiveData<JsonObject>()
    val closedSession = MutableLiveData<String>()


    fun listenReceiveMessage() {
        SupportChatSocketService.instance!!.subscribe(SUPPORT_RECEIVE_MESSAGE, Action1<JsonObject> {
            receivedMessage.postValue(it)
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
        SupportChatSocketService.instance!!.subscribe(SUPPORT_CLOSE_MESSAGE, Action1 {
            val sessionId = it!!.get("id").asString
            closedSession.postValue(sessionId)
        })
    }
}