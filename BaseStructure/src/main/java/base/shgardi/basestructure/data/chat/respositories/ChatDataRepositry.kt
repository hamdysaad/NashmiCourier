package base.shgardi.basestructure.data.chat.respositories

import android.util.Log
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data.chat.datasources.ChatSocketDataSource
import base.shgardi.basestructure.data.chat.responses.ChatListResponse
import base.shgardi.basestructure.data.chat.responses.ChatMessagesResponse
import base.shgardi.basestructure.data.chat.responses.LastMessageSentResponse
import base.shgardi.basestructure.data.chat.responses.ListOfUnreadMessagesResponse
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.ShgardiStatusCallback
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.domain.entities.SendChatMessageRequest
import base.shgardi.basestructure.domain.entities.SetMessageReadRequest
import base.shgardi.basestructure.domain.repositories.ChatRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject


open class ChatDataRepositry @Inject constructor(val apiService: BaseApiService, private val socketDataSource: ChatSocketDataSource) : ChatRepository {

    override fun getChatListAsync(
        orderId: String,
        callback: (Resource<ChatListResponse>?) -> Unit
    ) {

        object : CallDeferedDataLayer<ChatListResponse>() {

            override fun fetchData(): Deferred<Response<ChatListResponse>> {
                return apiService.getChatsListAsync(orderId)
            }

            override fun onFetchSuccess(response: ChatListResponse?) {
                callback(Resource.success(data = response))
            }

            override fun onError(messageError: DataLayerError) {
                Log.d("dfa", messageError.toString())
                callback(messageError?.let { Resource.error(it) })
            }

        }
    }

    override fun getLastChatMessageAsync(
        orderId: String,
        callback: (Resource<ChatMessagesResponse>?) -> Unit
    ) {
        object : CallDeferedDataLayer<LastMessageSentResponse>() {
            override fun onFetchSuccess(response: LastMessageSentResponse?) {
                callback(Resource.success(data = response?.response))
            }

            override fun onError(messageError: DataLayerError) {
                Timber.d("Get Last Message Error ${messageError.toString()}")
                callback(messageError?.let { Resource.error(it) })
            }

            override fun fetchData(): Deferred<Response<LastMessageSentResponse>> {
                return apiService.getLastChatMessageAsync(orderId)
            }
        }
    }

    override fun getListOfUnreadMessageCount(idsList: List<String>): ShgardiStatusCallback<ListOfUnreadMessagesResponse?> {
        return ShgardiStatusCallback<ListOfUnreadMessagesResponse?>().apply {
            DataLayerFactory.withDeferred {
                apiService.getListOfOrderUnreadMessagesCount(idsList)
            }.addOnSuccess {
                setSuccess(it)
            }.addOnError {
                setError(it)
            }.run()
        }
    }

    override suspend fun sendMessageGroup(sendChatMessageRequest: SendChatMessageRequest): Resource<Boolean> {
        return socketDataSource.sendGroupMessage(sendChatMessageRequest)
    }

    override suspend fun setMessageRead(messageId: String): Resource<Boolean> {
        return socketDataSource.setGroupMessageRead(SetMessageReadRequest( messageId))
    }

}
