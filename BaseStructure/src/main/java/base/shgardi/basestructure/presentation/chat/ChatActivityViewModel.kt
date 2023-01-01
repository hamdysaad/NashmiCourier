package base.shgardi.basestructure.presentation.chat

import android.webkit.URLUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.utiles.signalr.SingleLiveEvent
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.MessageResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.domain.entities.ChatUserItem
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.domain.usecaes.chat.GetChatListUseCase
import base.shgardi.basestructure.domain.usecaes.chat.ReceiveChatMessageUseCase
import base.shgardi.basestructure.domain.usecaes.chat.SendChatMessageUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ChatActivityViewModel @Inject constructor(
    private val getChatList: GetChatListUseCase,
    private val sendMessageUseCase: SendChatMessageUseCase,
    private val receiveMessageUseCase: ReceiveChatMessageUseCase,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val socketErrorListenerUseCase: SocketErrorListenerUseCase
) : ViewModel() {

    private var _socketErrorStateFlow: MutableStateFlow<String?>? = null
    var socketErrorStateFlow: StateFlow<String?>? = _socketErrorStateFlow

    private val messageWithLayout = HashMap<Pair<Int, Boolean>, Int>()  // get match layout

    /// change background color based on user type
    private val senderTypesWithColor = HashMap<Int, ChatUserItem>()
    val chatMessagesListLiveData = SingleLiveEvent<Resource<List<ChatMessage>?>>()
    val sendNewMessageLiveData = SingleLiveEvent<Resource<Boolean>?>()
    val newMessageReceivedLiveData = SingleLiveEvent<Resource<ChatMessage>?>()
    val newMessageReceivedFromApiLiveData = SingleLiveEvent<Resource<ChatMessage>?>()

    var userType: Int = 0
    lateinit var orderId: String

    fun initOrderId(id: String) {
        orderId = id
        connectSocket()
        initMaps()
        initReceiveMessage()
        initReceiveMessageFromApi()
        initSocketError()
    }

    fun initSocketError() {
        _socketErrorStateFlow = MutableStateFlow(null)
        socketErrorStateFlow = _socketErrorStateFlow
        socketErrorListenerUseCase.subscribe {
            viewModelScope.launch {
//                _socketErrorStateFlow?.value = it?.getMessage()
            }
        }
    }

    private fun initReceiveMessageFromApi() {
        receiveMessageUseCase.receiveMessageFromApi.observeForever { chatMessage ->
            when (chatMessage.status) {
                Status.SUCCESS ->
                    newMessageReceivedFromApiLiveData.postValue(
                        Resource(
                            status = Status.SUCCESS,
                            data = chatMessage?.data?.let {
                                handleMessageTypes(it)
                            })
                    )
                Status.ERROR ->
                    newMessageReceivedFromApiLiveData.postValue(Resource(status = Status.ERROR))
                Status.LOADING ->
                    newMessageReceivedFromApiLiveData.postValue(Resource(status = Status.LOADING))
                else -> {}
            }
        }
    }

    private fun initReceiveMessage() {
        receiveMessageUseCase.receiveMessage.observeForever { chatMessage ->
            when (chatMessage.status) {
                Status.SUCCESS -> {
                    if (chatMessage.data?.orderId == orderId)
                        newMessageReceivedLiveData.postValue(
                            Resource(
                                status = Status.SUCCESS,
                                data = handleMessageTypes(chatMessage.data)
                            )
                        )
                }
                Status.LOADING -> newMessageReceivedLiveData.postValue(Resource(status = Status.LOADING))

                else -> newMessageReceivedLiveData.postValue(Resource(status = Status.ERROR))
            }
        }
    }

    private fun connectSocket() {
        viewModelScope.launch(Dispatchers.IO) {
            socketConnectionUseCase.connectSocket()
        }
    }

    fun setMessageRead(messageId: String) {
        viewModelScope.launch {
            receiveMessageUseCase.setMessageRead(messageId)
        }

    }

    fun getChatList(orderId: String, userType: Int?) {
        receiveMessageUseCase.userType = userType ?: 0
        this.userType = userType ?: 0
        chatMessagesListLiveData.postValue(Resource.loading(null))
        getChatList.getChatListAsync(orderId, call = {
            when (it.status) {
                Status.SUCCESS ->
                    chatMessagesListLiveData.postValue(
                        Resource.success(
                            getMatchedLayoutForMessage(
                                it.data
                            )
                        )
                    )
                Status.ERROR -> chatMessagesListLiveData.postValue(Resource.error(it.strRes.toString()))
                else -> {}
            }
            Timber.d(it.data.toString())
        })
    }


    fun getMatchedLayoutForMessage(chatMessagesList: List<ChatMessage>?): List<ChatMessage>? {
        chatMessagesList?.map {
            handleMessageTypes(it)
        }
        return chatMessagesList
    }

    fun sendChatMessage(request: SendChatMessageRequest) {

        request.orderId = orderId
        if (request.voiceLength.isEmpty())
            request.voiceLength = "0"

        sendMessageUseCase.sendMessage(request, userType).onEach {
            when (it.status) {
                Status.SUCCESS -> {
                    receiveMessageUseCase.waitTimerToReceive(request.orderId)
                }
                else -> sendNewMessageLiveData.value = it
            }
        }.launchIn(viewModelScope)

    }

    private fun handleMessageTypes(message: ChatMessage): ChatMessage {
        val senderType = message.senderType == userType
        message.matchLayout = messageWithLayout[Pair(message.type, senderType)]
        message.chatUserDesign = senderTypesWithColor[message.senderType]

        /// check if message contain url or phone number
        if (message.type == MessageResponse.TEXT) {
            if (message.message is Number && (message.message.toString().length in (4..11)))
                message.messageTextType = ChatMessage.MessageTextType.PHONENUMBER
            else if (URLUtil.isValidUrl(message.message.toString()))
                message.messageTextType = ChatMessage.MessageTextType.URL
        }
        return message
    }

    fun receiveMessageFromNotification(message: String) {
        receiveMessageUseCase.receiveMessageFromNotification(message)
    }


    private fun initMaps() {
        messageWithLayout[Pair(ChatMessage.TYPE_TEXT, true)] = R.layout.chat_item_message_sent
        messageWithLayout[Pair(ChatMessage.TYPE_TEXT, false)] = R.layout.chat_item_message_received
        messageWithLayout[Pair(ChatMessage.TYPE_IMAGE, true)] = R.layout.chat_item_image_sent
        messageWithLayout[Pair(ChatMessage.TYPE_IMAGE, false)] = R.layout.chat_item_image_received
        messageWithLayout[Pair(ChatMessage.TYPE_VOICE, true)] = R.layout.chat_item_voice_sent
        messageWithLayout[Pair(ChatMessage.TYPE_VOICE, false)] = R.layout.chat_item_voice_received
        messageWithLayout[Pair(ChatMessage.TYPE_LOCATION, true)] = R.layout.chat_item_location_sent
        messageWithLayout[Pair(ChatMessage.TYPE_LOCATION, false)] =
            R.layout.chat_item_location_received

        senderTypesWithColor[UserType.USER.typeId] =
            ChatUserItem(R.drawable.bg_chat_message_user, R.color.white, R.drawable.user_default)
        senderTypesWithColor[UserType.DRIVER.typeId] = ChatUserItem(
            R.drawable.bg_chat_message_courier,
            R.color.black,
            R.drawable.courier_default
        )
        senderTypesWithColor[UserType.STORE.typeId] = ChatUserItem(
            R.drawable.bg_chat_message_partner,
            R.color.white,
            R.drawable.courier_default
        )
        senderTypesWithColor[UserType.ADMIN.typeId] = ChatUserItem(
            R.drawable.bg_chat_message_system,
            R.color.black,
            R.drawable.courier_default
        )
    }


    override fun onCleared() {
        super.onCleared()
        receiveMessageUseCase.receiveMessage.removeObserver {}
        chatMessagesListLiveData.removeObserver {}
        sendNewMessageLiveData.removeObserver {}
        newMessageReceivedLiveData.removeObserver {}
        newMessageReceivedFromApiLiveData.removeObserver {}
        // chatMessagesListLiveData.removeObserver()

    }
}