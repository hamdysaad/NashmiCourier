package com.mnasat.nashmi.courier.ui.fragment.chat

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.data.ShgardiUserType
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.chat.GetChatResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.DRIVER_CANCEL_ORDER
import com.mnasat.nashmi.courier.socket.MessageRequest
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.socket.SEND_MESSAGE_GROUP
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.DateUtils.toTimeOnly
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber

private var myJob: Job? = null

class ChatViewModel(val repo :  ChatFragmentRepo) : ViewModel() {


    val messagesResList = ArrayList<MessageResponse>()


    val receivedMessage = Transformations.switchMap(repo.signalRService.receiveMessage){


        it ?: return@switchMap  MutableLiveData<Message>(null)

        Timber.e("receiveMessage ${it}")

        val msgResponse = Parser.getChatMessageFromJson(it)

        if (orderId == msgResponse?.orderId) {
            SoundUtils.playSendChatMessageSound()
            handleReceivedMessage(msgResponse)
        }else
            MutableLiveData<Message>(null)
    }
//    val receivedMessage = MutableLiveData<Message>()
    val getAllMesseges = MutableLiveData<MutableList<Message>>()
    val getChatErrorMessage = MutableLiveData<String>()
    var orderId: String = ""


    val sendChatMessageReq = MutableLiveData<MessageRequest>()

    val sendChatMessageSocketResult = Transformations.switchMap(sendChatMessageReq){
        repo.sendChatMessageBySocket(it)
    }


    init {
        clearReceiveMessage()
    }

    fun sendMessage(request: MessageRequest) {

        request.connectionId = SignalRService().getConnId()
        request.isDriver = true

        sendChatMessageReq.value = request


//        SoundUtils.playSendChatMessageSound()
//        SignalRService.getInstance()!!.sendMessage(SEND_MESSAGE_GROUP, request)
    }

    fun listenReceiveMessage() {
       /* SignalRService.getInstance()?.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({

                    Timber.e("receiveMessage ${it}")
                    val msgResponse = Parser.getChatMessageFromJson(it)
                    if (orderId == msgResponse.orderId) {
                        handleReceivedMessage(msgResponse)
                        messageResponse.postValue(it)
                    }
                })*/

    }

    private fun handleGetAllMessages(data: GetChatResponse) {
        val messageItems = data.response

        messagesResList.let {
            it.clear()
            it.addAll(messageItems)
        }
        val messages = mutableListOf<Message>()
        for (item in messageItems) {
            try {
                var messageType = item.type
                var messageBody: Any? = null

                if (item.senderType != ShgardiUserType.DRIVER)
                    messageType = item.type * Message.RECEIVER_CONST

                when (item.type) {
                    Message.TYPE_TEXT_SENT -> {
                        messageBody = item.message
                    }
                    Message.TYPE_IMAGE_SEND -> {
                        messageBody = item.imageUrl
                    }
                    Message.TYPE_LOCATION_SEND -> {
                        messageBody = item.location
                    }
                    Message.TYPE_VOICE_SEND -> {
                        messageBody = item.voiceNoteUrl
                    }
                }

                val message = Message.Builder(messageType).message(messageBody!!)
                        .time(item.messageDate.toTimeOnly()).chatType(ChatTypes.ORDER_CHAT)
                        .senderType(item.senderType!!)
                        .senderName(item.senderName!!)
                        .senderImage(item.senderImageUrl).build()

                messages.add(message)
            } catch (e: Exception) {
            }

        }
        getAllMesseges.postValue(messages)
    }


    fun getChat(orderId : String?) {

        orderId ?: return

        viewModelScope.launch {
            when (val response = repo.getChat(orderId)) {
                is APICallResult.Success<*> -> {
                    handleGetAllMessages(response.data as GetChatResponse)
                }

                is APICallResult.Error<*> -> {
                    getChatErrorMessage.postValue(response.toErrorMessage().toString())
                }
            }
        }

    }


    private fun handleReceivedMessage(msgResponse: MessageResponse): MutableLiveData<Message> {

        val receivedMessage = MutableLiveData<Message>()

        if(isMessageExist(msgResponse)) return receivedMessage

        messagesResList.add(msgResponse)


        if (msgResponse.message == "")
            return receivedMessage


        when (msgResponse.type) {
            MessageResponse.TEXT -> {
                val senderType =
                        if (msgResponse.senderType == ShgardiUserType.DRIVER) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED


                Log.d("TestingMessage ", "viewModel " + msgResponse.senderType)
                receivedMessage.postValue(
                        msgResponse.senderName?.let {
                            msgResponse.senderType?.let { it1 ->
                                Message.Builder(senderType).message(msgResponse.message!!)
                                        .time(msgResponse.messageDate.toTimeOnly()).chatType(ChatTypes.ORDER_CHAT)
                                        .senderType(it1).senderName(it)
                                        .senderImage(msgResponse.senderImageUrl).build()
                            }
                        }
                )
            }

            MessageResponse.IMAGE -> {
                val senderType =
                        if (msgResponse.senderType == ShgardiUserType.DRIVER) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED

                receivedMessage.postValue(
                        Message.Builder(senderType).message(msgResponse.imageUrl!!)
                                .time(msgResponse.messageDate.toTimeOnly()).chatType(ChatTypes.ORDER_CHAT)
                                .senderType(msgResponse.senderType!!).senderName(msgResponse.senderName!!)
                                .senderImage(msgResponse.senderImageUrl).build()
                )

            }
            MessageResponse.LOCATION -> {
                val senderType =
                        if (msgResponse.senderType == ShgardiUserType.DRIVER) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED

                receivedMessage.postValue(
                        Message.Builder(senderType).message(msgResponse.location!!)
                                .time(msgResponse.messageDate.toTimeOnly()).chatType(ChatTypes.ORDER_CHAT)
                                .senderType(msgResponse.senderType!!).senderName(msgResponse.senderName!!)
                                .senderImage(msgResponse.senderImageUrl).build()
                )
            }

            MessageResponse.VOICE -> {
                val senderType =
                        if (msgResponse.senderType == ShgardiUserType.DRIVER) Message.TYPE_VOICE_SEND else Message.TYPE_VOICE_RECEIVED

                receivedMessage.postValue(
                        Message.Builder(senderType).message(msgResponse.voiceNoteUrl!!)
                                .time(msgResponse.messageDate.toTimeOnly()).chatType(ChatTypes.ORDER_CHAT)
                                .senderType(msgResponse.senderType!!).senderName(msgResponse.senderName!!)
                                .senderImage(msgResponse.senderImageUrl).build()
                )
            }

        }

        return receivedMessage

    }

    private fun isMessageExist(msgResponse: MessageResponse): Boolean {

        messagesResList.forEach {
            if(it.messageDate == msgResponse.messageDate) return true
        }

        return false
    }




    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }

    fun resendMessage() {
        sendChatMessageReq.value?.let {
            sendChatMessageReq.value = it
        }
    }

    fun clearReceiveMessage() {
        repo.signalRService.receiveMessage.value = null
    }

}