package com.mnasat.nashmi.courier.data.repositories.repositries


import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.domain.models.requests.MessageRequest
import com.mnasat.nashmi.courier.presentation.utiles.SEND_MESSAGE_GROUP
import timber.log.Timber


class ChatFragmentRepo(val courierSignalRService: CourierSignalRService, val contextProviders: ContextProviders) : BaseRepository() {


    suspend fun getChat(orderId: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getChatsAsync(orderId).await()
        })
    }


    fun sendChatMessageBySocket(req: MessageRequest): LiveData<Resource<String?>> {

        return object : SocketBoundResource<String?>(contextProviders , courierSignalRService){

            override fun onInvokeSuccess(data : String?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = req

            override fun getEvent(): String = SEND_MESSAGE_GROUP


            override fun getSuccessData(): String = ""

        }.asLiveData()
    }
}
