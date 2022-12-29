package base.shgardi.basestructure.domain.usecaes.chat

import base.shgardi.basestructure.base.utiles.ChatTypes
import base.shgardi.basestructure.base.utiles.DateUtils.toTimeDate
import base.shgardi.basestructure.data.chat.responses.ChatMessagesResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status.*
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.domain.repositories.ChatRepository
import javax.inject.Inject

class GetChatListUseCase @Inject constructor(private val chatRepository: ChatRepository) {

    fun getChatListAsync(orderId: String, call: (Resource<List<ChatMessage>>) -> Unit) {

        call(Resource.loading(null))
        chatRepository.getChatListAsync(orderId) {

            when (it?.status) {
                SUCCESS -> {
                    val messages = it.data?.response?.let { it1 -> mapResponseToMessages(it1) }
                    call(Resource(SUCCESS, data = messages))
                }
                ERROR ->
                    call(Resource(ERROR, message = it.message))
                else -> {}
            }

        }
    }

    private fun mapResponseToMessages(messageItems: List<ChatMessagesResponse>): List<ChatMessage> {

        val messages = mutableListOf<ChatMessage>()
        for (item in messageItems) {
            try {
                val messageType = item.type
                var messageBody: Any? = null

                when (item.type) {
                    ChatMessage.TYPE_TEXT_SENT -> {
                        messageBody = item.messageBody
                    }
                    ChatMessage.TYPE_IMAGE_SEND -> {
                        messageBody = item.imageUrl
                    }
                    ChatMessage.TYPE_LOCATION_SEND -> {
                        messageBody = item.location
                    }
                    ChatMessage.TYPE_VOICE_SEND -> {
                        messageBody = item.voiceNoteUrl
                    }
                }

                val message = ChatMessage.Builder(messageType).message(messageBody!!)
                    .time(item.messageDate.toTimeDate()).chatType(ChatTypes.ORDER_CHAT)
                    .senderType(item.senderType!!)
                    .senderName(item.senderName!!)
                    .orderId(item.orderId)
                    .voiceLength(item.voiceLength)
                    .chatMessageId(item.messageId!!)
                    .senderImage(item.senderImageUrl).build()

                messages.add(message)

            } catch (e: Exception) {
            }

        }
        return messages
    }
}