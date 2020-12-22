package com.mnasat.nashmi.courier.ui.fragment.chat


import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.service.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.utilis.SoundUtils
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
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
