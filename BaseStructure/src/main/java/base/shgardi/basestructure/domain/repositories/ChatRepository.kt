package base.shgardi.basestructure.domain.repositories

import base.shgardi.basestructure.data.chat.responses.ChatListResponse
import base.shgardi.basestructure.data.chat.responses.ChatMessagesResponse
import base.shgardi.basestructure.data.chat.responses.ListOfUnreadMessagesResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.ShgardiStatusCallback
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest


interface ChatRepository {

    fun getChatListAsync(orderId: String, callback: (Resource<ChatListResponse>?) -> Unit)
    fun getLastChatMessageAsync(
        orderId: String,
        callback: (Resource<ChatMessagesResponse>?) -> Unit
    )

    fun getListOfUnreadMessageCount(idsList: List<String>): ShgardiStatusCallback<ListOfUnreadMessagesResponse?>


    suspend fun sendMessageGroup(sendChatMessageRequest: SendChatMessageRequest): Resource<Boolean>
    suspend  fun setMessageRead(messageId : String) : Resource<Boolean>

}
