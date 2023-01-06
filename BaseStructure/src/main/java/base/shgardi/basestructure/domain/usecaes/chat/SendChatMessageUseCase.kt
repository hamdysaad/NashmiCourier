package base.shgardi.basestructure.domain.usecaes.chat

import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.domain.repositories.ChatRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(val repository: ChatRepository) {

    fun sendMessage(
        sendChatMessageRequest: SendChatMessageRequest,
        userType: Int,
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
    ) = flow {
        emit(Resource(Status.LOADING))
        sendChatMessageRequest.isDriver = userType == UserType.DRIVER.typeId
        val resource = repository.sendMessageGroup(sendChatMessageRequest)
        Timber.d("sendMessage resource $resource ")
        emit(resource)
    }.flowOn(dispatcher)


}