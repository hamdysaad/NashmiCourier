package com.mnasat.nashmi.courier.ui.fragment.chat

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.utilis.Parser

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener

class ChatViewModel : ViewModel() {

    val messageResponse = MutableLiveData<JsonObject>()
    val receivedMessage = MutableLiveData<Message>()

    fun sendMessage(request: MessageRequest) {
        request.connectionId = SocketService.connectionId
        SocketService.instance!!.sendMessage(SEND_MESSAGE, request)
    }

    fun listenReceiveMessage() {
        if (SocketService.instance != null) {
            SocketService.instance!!.subscribe(RECEIVE_MESSAGE, HubEventListener {
                val responseObject: JsonObject? = it!!.arguments[0].asJsonObject
                val msgResponse = Parser.getChatMessageFromJson(responseObject!!)
                handleReceivedMessage(msgResponse)
                messageResponse.postValue(responseObject)
            })
        }
    }

    private fun handleReceivedMessage(msgResponse: MessageResponse) {
        if (msgResponse.message == "")
            return

        when (msgResponse.type) {
            MessageResponse.TEXT -> {
                val senderType = if (msgResponse.connectionId == SocketService.connectionId) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.message!!).build())
            }

            MessageResponse.IMAGE -> {
                val senderType = if (msgResponse.connectionId == SocketService.connectionId) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.imageUrl!!).build())

            }
            MessageResponse.LOCATION -> {
                val senderType = if (msgResponse.connectionId == SocketService.connectionId) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.location!!).build())
            }

        }

    }


    fun sendCancelReason(request: CancelOrderModel) {
        SocketService.instance!!.sendMessage(DRIVER_CANCEL_ORDER, request)
    }

}