package base.shgardi.basestructure.data.chat.datasources

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.domain.entities.SetMessageReadRequest
import base.shgardi.basestructure.socket.BasSocketInvocationMethodsEnum
import base.shgardi.basestructure.socket.SocketService
import javax.inject.Inject

class ChatSocketDataSource @Inject constructor(val socketService : SocketService) {

    suspend fun sendGroupMessage(request : SendChatMessageRequest) :  Resource<Boolean>{
       return socketService.invoke(BasSocketInvocationMethodsEnum.SEND_MESSAGE_GROUP.method, request)
    }

    suspend fun setGroupMessageRead(request : SetMessageReadRequest) :  Resource<Boolean>{
       return socketService.invoke(BasSocketInvocationMethodsEnum.SET_CHAT_MESSAGE_READ.method, request)
    }
}