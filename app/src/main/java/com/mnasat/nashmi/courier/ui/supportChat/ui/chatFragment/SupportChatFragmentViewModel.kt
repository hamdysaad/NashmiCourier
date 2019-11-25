package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.ChatTypes
import com.mnasat.nashmi.courier.model.markAsRead.MarkAsReadRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.fragment.chat.Message
import com.mnasat.nashmi.courier.utilis.SUCCESS
import com.mnasat.nashmi.courier.utilis.toTimeDate
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response

import com.mnasat.nashmi.courier.ui.supportChat.model.SenderType

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class SupportChatFragmentViewModel : ViewModel() {

    val TAG = SupportChatFragmentViewModel::class.java.simpleName
    val getAllMessages = MutableLiveData<MutableList<Message>>()
    val markAsRead = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()


    fun getChat(chatSessionId: Response) {
        if (chatSessionId.id.isEmpty())
            return

        GlobalScope.launch(Dispatchers.Main) {
            val response = ApiManager().networkInterface.getSupportChatAsync(chatSessionId.id).await()


            if (response.code() != SUCCESS) {
                errorMessage.postValue(response.message().plus(response.code()))
                return@launch
            }

            val messageItems = response.body()!!.response
            val messages = mutableListOf<Message>()
            for (item in messageItems) {
                try {
                    var messageType = item.meesageType
                    var messageBody: Any? = null

                    if (item.senderType == SenderType.USER || item.senderType == SenderType.SUPPORT)
                        messageType = item.meesageType * Message.RECEIVER_CONST

                    when (item.meesageType) {
                        Message.TYPE_TEXT_SENT -> {
                            messageBody = item.message
                        }
                        Message.TYPE_IMAGE_SEND -> {
                            messageBody = item.imageUrl
                        }
                        Message.TYPE_LOCATION_SEND -> {
                            messageBody = item.locationUrl
                        }
                    }


                    val message = Message.Builder(messageType)
                            .message(messageBody!!)
                            .time(item.messageDate.toTimeDate())
                            .chatType(ChatTypes.SUPPORT_CHAT).build()

                    messages.add(message)
                } catch (e: Exception) {
                }

            }
            getAllMessages.postValue(messages)
        }
    }


    fun markAsRead(sessionId: String) {
        GlobalScope.launch(Dispatchers.Main) {
            val request = MarkAsReadRequest(sessionId)
            val response = ApiManager().networkInterface.markAsReadAsync(request).await()
            if (response.isSuccessful) {
                markAsRead.postValue(true)
            }
        }
    }
}