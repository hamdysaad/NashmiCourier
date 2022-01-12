package com.mnasat.nashmi.courier.presentation.models

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.observe
import base.shgardi.basestructure.data.service.response.ChatMessagesResponse
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent

class ChatUnreadMessagesEventSingle(val courierSignalRService: CourierSignalRService) {


    private var canPostUnReadMessage: Boolean = true

    val messagesCountMap = HashMap<String, Int>()

    val unReadMessagesObserversMap = HashMap<String , MutableLiveData<Int>>()

    private val allMessages = HashMap<String, MutableList<ChatMessagesResponse?>>()

    val onReceiveMessageLiveData = SingleLiveEvent<ChatMessagesResponse?>()

    init {

        courierSignalRService.receiveMessage.observeForever {
            onReceiveMessage(it)
        }
    }


    /*From socket or push notification*/
    private fun onReceiveMessage(messageResponse: ChatMessagesResponse?) {
        val message = messageResponse
        message?.orderId?.let { orderId ->

            val list = allMessages[orderId] ?: mutableListOf()

            //if messageFound
            list.forEach {
                if (it?.messageDate == message.messageDate) {
                    return
                }
            }

            postUnReadMessage(orderId )
            onReceiveMessageLiveData.postValue(message)
            list.add(message)

            allMessages[orderId] = list
        }
    }

    fun setMessages(orderId: String, messages: MutableList<ChatMessagesResponse?>) {

        allMessages[orderId] = messages

    }

    private fun postUnReadMessage(orderId: String) {

        if(canPostUnReadMessage){

            var  count = 0

            count = messagesCountMap[orderId] ?: 0

            count++

            messagesCountMap[orderId] = count

            unReadMessagesObserversMap[orderId]?.postValue(messagesCountMap[orderId])
        }
    }



     fun postReadMessage(orderId: String) {

        if(canPostUnReadMessage){
            messagesCountMap[orderId] = 0
            unReadMessagesObserversMap[orderId]?.postValue(messagesCountMap[orderId])
        }
    }



    fun registerUnReadMessages(orderId : String? ,  lifecycleOwner: LifecycleOwner , callback  : (Int) -> Unit){


        orderId ?: return

        try {

            unReadMessagesObserversMap[orderId] = MutableLiveData<Int>().apply{

                observe(lifecycleOwner){
                     messagesCountMap[orderId]?.let { it1 -> callback.invoke(it1) }
                }

                postValue( messagesCountMap[orderId])
            }



        }catch (ex : Exception){

            ex.printStackTrace()
        }
    }


    fun onStart(orderId: String){

        canPostUnReadMessage = false

        messagesCountMap[orderId] = 0

        postUnReadMessage(orderId)

    }


    fun onDestory(){
        canPostUnReadMessage = true
    }
}