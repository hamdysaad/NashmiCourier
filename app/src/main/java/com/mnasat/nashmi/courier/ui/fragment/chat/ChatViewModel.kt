package com.mnasat.nashmi.courier.ui.fragment.chat

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.service.signalr.SignalRService

import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.fragment.chat.Message.Companion.RECEIVER_CONST
import com.mnasat.nashmi.courier.utilis.*
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

import kotlinx.coroutines.*
import java.net.ConnectException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

private var myJob: Job? = null

class ChatViewModel : ViewModel() {

    val messageResponse = MutableLiveData<JsonObject>()
    val receivedMessage = MutableLiveData<Message>()
    val getAllMesseges = MutableLiveData<MutableList<Message>>()
    val getChatErrorMessage = MutableLiveData<String>()
    private var orderId: String = ""

    fun sendMessage(request: MessageRequest) {
        request.connectionId = SignalRService.connectionId
        request.isDriver = true
        SoundUtils.playSendChatMessageSound()
        SignalRService.instance!!.sendMessage(SEND_MESSAGE_GROUP, request)
    }

    fun listenReceiveMessage() {
        SignalRService.instance?.receiveMessage!!.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    val msgResponse = Parser.getChatMessageFromJson(it)
                    if (orderId == msgResponse.orderId) {
                        handleReceivedMessage(msgResponse)
                        messageResponse.postValue(it)
                    }
                })

    }


    fun getChat() {
        orderId = FastSave.getInstance().getString(ORDER_ID, "")


        myJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                val orderId = orderId
                withTimeout(TIMEOUT) {
                    val response = ApiManager().networkInterface.getChats(orderId).await()

                    if (response.code() != SUCCESS) {
                        getChatErrorMessage.postValue(response.message().plus(response.code()))
                        return@withTimeout
                    }

                    val messageItems = response.body()!!.response
                    val messages = mutableListOf<Message>()
                    for (item in messageItems) {
                        try {
                            var messageType = item.type
                            var messageBody: Any? = null

                            if (!item.isMe!!)
                                messageType = item.type * RECEIVER_CONST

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
                                    .time(item.messageDate.toTimeDate())
                                    .senderName(item.senderName!!)
                                    .senderType(item.senderType!!)
                                    .senderImage(item.senderImageUrl)
                                    .build()

                            messages.add(message)
                        } catch (e: Exception) {
                        }

                    }
                    getAllMesseges.postValue(messages)
                }
            } catch (e: UnknownHostException) {

            } catch (e: RuntimeException) {
                e.printStackTrace()
            } catch (e: Throwable) {
                e.printStackTrace()
            } catch (e: TimeoutCancellationException) {
                e.printStackTrace()
            } catch (e: SSLHandshakeException) {
                e.printStackTrace()
            } catch (e: UnknownHostException) {
                e.printStackTrace()
            } catch (e: SSLException) {
                e.printStackTrace()
            } catch (e: ConnectException) {
                e.printStackTrace()
            }
        }
    }


    private fun handleReceivedMessage(msgResponse: MessageResponse) {
        if (msgResponse.message == "")
            return

        when (msgResponse.type) {
            MessageResponse.TEXT -> {
                val senderType = if (msgResponse.connectionId == SignalRService.connectionId) Message.TYPE_TEXT_SENT else Message.TYPE_TEXT_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.message!!)
                        .time(msgResponse.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                        .senderName(msgResponse.senderName!!)
                        .senderType(msgResponse.senderType!!)
                        .senderImage(msgResponse.senderImageUrl)

                        .build())
            }

            MessageResponse.IMAGE -> {
                val senderType = if (msgResponse.connectionId == SignalRService.connectionId) Message.TYPE_IMAGE_SEND else Message.TYPE_IMAGE_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.imageUrl!!)
                        .time(msgResponse.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                        .senderName(msgResponse.senderName!!)
                        .senderType(msgResponse.senderType!!)
                        .senderImage(msgResponse.senderImageUrl)
                        .build())

            }
            MessageResponse.LOCATION -> {
                val senderType = if (msgResponse.connectionId == SignalRService.connectionId) Message.TYPE_LOCATION_SEND else Message.TYPE_LOCATION_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.location!!)
                        .time(msgResponse.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                        .senderName(msgResponse.senderName!!)
                        .senderType(msgResponse.senderType!!)
                        .senderImage(msgResponse.senderImageUrl)
                        .build())
            }

            MessageResponse.VOICE -> {
                val senderType = if (msgResponse.connectionId == SignalRService.connectionId) Message.TYPE_VOICE_SEND else Message.TYPE_VOICE_RECEIVED
                receivedMessage.postValue(Message.Builder(senderType).message(msgResponse.voiceNoteUrl!!)
                        .time(msgResponse.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                        .senderName(msgResponse.senderName!!)
                        .senderType(msgResponse.senderType!!)
                        .senderImage(msgResponse.senderImageUrl)
                        .build())

            }
        }

    }


    fun sendCancelReason(request: CancelOrderModel) {
        SignalRService.instance!!.sendMessage(DRIVER_CANCEL_ORDER, request)
    }



    override fun onCleared() {
        super.onCleared()
        myJob?.cancel()
    }
}