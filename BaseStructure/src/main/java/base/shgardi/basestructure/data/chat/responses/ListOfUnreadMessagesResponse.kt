package base.shgardi.basestructure.data.chat.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class ListOfUnreadMessagesResponse : AppBaseResponse() {
    var response: List<UnreadCount>? = null
}


data class UnreadCount(
    val orderId: String,
    val unReadedMessageCount: Int
)