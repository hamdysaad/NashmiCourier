package base.shgardi.basestructure.domain.usecaes.chat

import base.shgardi.basestructure.data.chat.responses.UnreadCount
import base.shgardi.basestructure.domain.repositories.ChatRepository
import javax.inject.Inject

open class GetUnreadMessagesUseCase @Inject constructor(private val chatRepository: ChatRepository) {

    open fun getListOfOrdersUnreadMessagesCount(ids: List<String>, call: (List<UnreadCount>) -> Unit) {
        chatRepository.getListOfUnreadMessageCount(ids).onSuccess { response ->
            response?.response?.let { call(it) }
        }
    }


}