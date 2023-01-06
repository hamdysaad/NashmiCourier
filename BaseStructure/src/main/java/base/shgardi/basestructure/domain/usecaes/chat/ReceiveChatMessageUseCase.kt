package base.shgardi.basestructure.domain.usecaes.chat

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.utiles.ChatTypes
import base.shgardi.basestructure.base.utiles.DateUtils.toTimeDate
import base.shgardi.basestructure.data.chat.responses.ChatMessagesResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.domain.repositories.ChatRepository
import base.shgardi.basestructure.socket.*
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.internal.LinkedTreeMap
import com.google.gson.stream.JsonReader
import kotlinx.coroutines.*
import timber.log.Timber
import java.io.StringReader
import javax.inject.Inject

class ReceiveChatMessageUseCase @Inject constructor(
    socket: BaseSocket,
    private val chatRepository: ChatRepository,
    var userType: Int? = null
) : BaseSocketMethods<ChatMessagesResponse? , BaseSocket>(socket) {


    val receiveMessage by lazy { MutableLiveData<Resource<ChatMessage?>>() }
    val receiveMessageFromApi by lazy { MutableLiveData<Resource<ChatMessage?>>() }
    var timerJob: Job? = null
    //var userType: Int? = null

    init {
        subscribe {
            Timber.d("NewMessage Received ${it.toString()}")
            Timber.d("userType  ${userType.toString()}")
            if (it?.senderType == userType)
                timerJob?.cancel()
            it?.let { it1 ->
                receiveMessage.postValue(
                    Resource(
                        status = Status.SUCCESS,
                        data = mapResponseToMessages(it1)
                    )
                )
            }
        }
    }


    override fun setSocketListener(socketSocketListener: (Any?) -> Unit, socket: BaseSocket) {
        socket.receiveMessageListener = socketSocketListener
    }

    override fun parseJsonToModel(it: Any?): ChatMessagesResponse? {
        return try {
            Timber.e("parseJsonToModel ${it.toString()}")
            val gson = Gson()
            val jsonObject  =  gson.toJson(it)
            gson.fromJson(jsonObject, ChatMessagesResponse::class.java)
        } catch (ex: Exception) {
            ex.printStackTrace()
            null
        }
    }


    suspend fun setMessageRead(messageId: String , dispatcher: CoroutineDispatcher = Dispatchers.Default) = withContext(dispatcher){
        chatRepository.setMessageRead(messageId)
    }

    fun receiveMessageFromNotification(message: String) {
        try {
            val jsonMessage = Gson().fromJson(message, JsonObject::class.java)
            val gson = Gson()
            val parsingMessage = gson.fromJson(jsonMessage, ChatMessagesResponse::class.java)
            parsingMessage?.let { receiveMessage.postValue(Resource(status = Status.ERROR)) }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    fun waitTimerToReceive(
        orderId: String?
    ) {
        timerJob = CoroutineScope(Dispatchers.IO).launch {
            delay(5 * 1000L)
            getLastSentMessage(orderId)
        }
    }

    private fun getLastSentMessage(orderId: String?) {
        chatRepository.getLastChatMessageAsync(orderId ?: "") {
            when (it?.status) {
                Status.SUCCESS -> {
                    receiveMessageFromApi.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = it.data?.let { message ->
                                mapResponseToMessages(
                                    message
                                )
                            })
                    )
                    timerJob?.cancel()

                }
                Status.ERROR -> {
                    timerJob?.cancel()
                    receiveMessage.postValue(Resource(status = Status.ERROR))
                }
                Status.LOADING -> {
                }
                Status.EMPTY -> {
                }
                null -> {
                }
            }
        }

    }

    private fun mapResponseToMessages(messageItem: ChatMessagesResponse): ChatMessage? {

        val message: ChatMessage
        try {
            val messageType = messageItem.type
            var messageBody: Any? = null

            when (messageItem.type) {
                ChatMessage.TYPE_TEXT_SENT -> {
                    messageBody = messageItem.messageBody
                }
                ChatMessage.TYPE_IMAGE_SEND -> {
                    messageBody = messageItem.imageUrl
                }
                ChatMessage.TYPE_LOCATION_SEND -> {
                    messageBody = messageItem.location
                }
                ChatMessage.TYPE_VOICE_SEND -> {
                    messageBody = messageItem.voiceNoteUrl
                }
            }

            message = ChatMessage.Builder(messageType).message(messageBody!!)
                .time(messageItem.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                .senderType(messageItem.senderType ?: 0)
                .senderName(messageItem.senderName ?: "")
                .voiceLength(messageItem.voiceLength)
                .originalTime(messageItem.messageDate)
                .chatMessageId(messageItem.messageId ?: "")
                .orderId(messageItem.orderId)
                .senderImage(messageItem.senderImageUrl).build()
            return message

        } catch (e: Exception) {
            Timber.d(e.toString())
        }

        return null
    }

}