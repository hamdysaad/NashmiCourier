package com.mnasat.nashmi.courier.ui.fragment.chat

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.observe
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.courier.utilis.SingleLiveEvent

class ChatUnreadMessagesEventSingle(val signalRService: SignalRService) {


    private var canPostUnReadMessage: Boolean = true

    val messagesCountMap = HashMap<String, Int>()

    val unReadMessagesObserversMap = HashMap<String , MutableLiveData<Int>>()

    private val allMessages = HashMap<String, MutableList<MessageResponse?>>()

    val onReceiveMessageLiveData = SingleLiveEvent<MessageResponse?>()


    init {

        signalRService.receiveMessage.observeForever {
            onReceiveMessage(it)
        }

    }


    /*From socket or push notification*/
    private fun onReceiveMessage(messageJson: JsonObject?) {

        messageJson ?: return

        val message = Parser.getChatMessageFromJson(messageJson)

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

    fun setMessages(orderId: String, messages: MutableList<MessageResponse?>) {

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