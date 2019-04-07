package com.mnasat.nashmi.courier.ui.fragment.chat

import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.ViewModel
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.service.CustomLocationTestService
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.socket.RECEIVE_MESSAGE
import com.mnasat.nashmi.courier.socket.SEND_MESSAGE
import com.mnasat.nashmi.courier.utilis.Parser

import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener

class ChatViewModel : ViewModel() {

    val messageResponse = MutableLiveData<JsonObject>()
    val receivedMessage = MutableLiveData<Message>()

    fun sendMessage(request: MessageRequest) {
        request.connectionId = CustomLocationTestService.connectionId

        CustomLocationTestService.instance!!.sendMessage(SEND_MESSAGE, request)
    }

    fun listenReceiveMessage() {
        if (CustomLocationTestService.instance != null) {
            CustomLocationTestService.instance!!.subscribe(RECEIVE_MESSAGE, HubEventListener {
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
                val senderType = if (msgResponse.connectionId == CustomLocationTestService.connectionId) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.message!!).build())
            }

            MessageResponse.IMAGE -> {
                val senderType = if (msgResponse.connectionId == CustomLocationTestService.connectionId) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.imageUrl!!).build())

            }
            MessageResponse.LOCATION -> {
                val senderType = if (msgResponse.connectionId == CustomLocationTestService.connectionId) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.location!!).build())
            }

        }

    }

}