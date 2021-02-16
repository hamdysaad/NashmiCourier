package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.newRunningOrders.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.utilis.Parser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RunningOrderVM(signalRService: SignalRService ,  val repo : MainFragmentRepo)  : ViewModel(){


    val messagesChatMap = HashMap<String , ArrayList<MessageResponse>>()

    val messageBadgesCount = MutableLiveData<HashMap<String , ArrayList<MessageResponse>>>()


    val runningOrdersLiveData = MutableLiveData<RunningOrdersResponse?>()
    val newRunningOrdersLiveData = MutableLiveData<NewRunningOrdersResponse?>()



    val errorMessage = MutableLiveData<String>()

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem
    val dropOffUpdated = signalRService.orderDropOffUpdated

    val receiveMessage = signalRService.receiveMessage

    val orderCanceled = signalRService.orderedCanceled

//    fun getRunningOrders() {
//
//        clearMessageChat()
//
//        viewModelScope.launch(Dispatchers.IO) {
//
//            when (val response = repo.getRunningOrders()) {
//                is APICallResult.Success<*> -> {
//                    val responseBody = response.data as RunningOrdersResponse
//                    runningOrdersLiveData.postValue(responseBody)
//                }
//
//                is APICallResult.Error<*> -> {
//                    errorMessage.postValue(response.toErrorMessage().toString())
//                }
//            }
//        }
//    }

    fun getNewRunningOrders() {

        if(newRunningOrdersLiveData.value?.response != null) return

        clearMessageChat()

        viewModelScope.launch(Dispatchers.IO) {

            when (val response = repo.getNewRunningOrders()) {
                is APICallResult.Success<*> -> {

                    val data = response.data
                    if( data is  NewRunningOrdersResponse){
                        newRunningOrdersLiveData.postValue(data)
                    }
                    else
                        newRunningOrdersLiveData.postValue(null)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }
        }
    }


    fun refreshRunningOrders(){
        newRunningOrdersLiveData.value?.response = null

        getNewRunningOrders()


    }

    fun clearMessageChat() {
        messagesChatMap.clear()
        messageBadgesCount.value = messagesChatMap
    }

    fun onRecieveMessage(messageJson: JsonObject) {


        val message = Parser.getChatMessageFromJson(messageJson)

        message?.orderId?.let { orderId ->

            val list =  messagesChatMap[orderId] ?: ArrayList()

            //if messageFound
            list.forEach {
                if(it.messageDate == message.messageDate)   {
//                    messageBadgesCount.value = MessageChatBadge(orderId , list.size.toString())
                    messageBadgesCount.value = messagesChatMap
                    return
                }
            }

            list.add(message)
            messagesChatMap[orderId] = list
//            messageBadgesCount.value = MessageChatBadge(orderId , list.size.toString())
            messageBadgesCount.value = messagesChatMap

        }
    }

}