package base.shgardi.basestructure.data.chat.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class ChatListResponse : AppBaseResponse() {

    var response : MutableList<ChatMessagesResponse>? = null

}