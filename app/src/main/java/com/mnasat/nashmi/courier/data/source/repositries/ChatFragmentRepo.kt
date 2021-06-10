package com.mnasat.nashmi.courier.data.source.repositries


import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.service.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.domain.models.requests.MessageRequest
import com.mnasat.nashmi.courier.presentation.utiles.SEND_MESSAGE_GROUP
import timber.log.Timber


class ChatFragmentRepo(val signalRService: SignalRService , val contextProviders: ContextProviders) : BaseRepository() {


    suspend fun getChat(orderId: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getChats(orderId).await()
        })
    }


    fun sendChatMessageBySocket(req: MessageRequest): LiveData<Resource<String?>> {

        return object : SocketBoundResource<String?>(contextProviders , signalRService){

            override fun onInvokeSuccess(data : String?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = req

            override fun getEvent(): String = SEND_MESSAGE_GROUP


            override fun getSuccessData(): String? = ""

        }.asLiveData()
    }
}
