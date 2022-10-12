package com.mnasat.nashmi.courier.presentation.supportchat

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.MarkMessageAsReadRequest
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.models.ChatTypes
import com.mnasat.nashmi.courier.presentation.models.Message
import com.mnasat.nashmi.courier.presentation.models.SenderType
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTime
import com.mnasat.nashmi.courier.presentation.utiles.SUCCESS
import com.mnasat.nashmi.courier.presentation.utiles.TIMEOUT
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

@HiltViewModel
class SupportChatFragmentViewModel @Inject constructor(
    private val apiServices: ApiServices
): ViewModel() {

    val TAG = SupportChatFragmentViewModel::class.java.simpleName
    val getAllMessages = MutableLiveData<MutableList<Message>>()
    val markAsRead = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()


    fun getChat(chatSessionId: ChatSessionsResponse) {
        if (chatSessionId.id.isEmpty())
            return

        try {
            CoroutineScope(Dispatchers.Main).launch {
                val response = withTimeout(TIMEOUT) {
                    apiServices.getSupportChatAsync(chatSessionId.id).await()
                }


                if (response.code() != SUCCESS) {
                    errorMessage.postValue(response.message().plus(response.code()))
                    return@launch
                }

                val messageItems = response.body()?.supportMessageList
                val messages = mutableListOf<Message>()
                for (item in messageItems ?: return@launch) {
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
                            .message(messageBody ?: return@launch)
                            .time(item.messageDate.toTime())
                            .chatType(ChatTypes.SUPPORT_CHAT).build()

                        messages.add(message)
                    } catch (e: Exception) {
                    }

                }
                getAllMessages.postValue(messages)
            }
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


    fun markAsRead(sessionId: String) {
        try {
            GlobalScope.launch(Dispatchers.Main) {
                val request = MarkMessageAsReadRequest(sessionId)
                val response = withTimeout(TIMEOUT) {
                    apiServices.markAsReadAsync(request).await()
                }
                if (response.isSuccessful) {
                    markAsRead.postValue(true)
                }
            }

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