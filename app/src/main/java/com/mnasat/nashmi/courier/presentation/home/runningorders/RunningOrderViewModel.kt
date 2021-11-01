package com.mnasat.nashmi.courier.presentation.home.runningorders

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RunningOrderViewModel(signalRService: SignalRService, val repo: MainFragmentRepo) :
    ViewModel() {


    val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()

    val messageBadgesCount = MutableLiveData<HashMap<String, ArrayList<MessageResponse>>>()

    val newRunningOrdersLiveData = MutableLiveData<Resource<GetRunningOrdersResponse?>>()

    val errorMessage = MutableLiveData<String>()

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem
    val dropOffUpdated = signalRService.orderDropOffUpdated

    val receiveMessage = signalRService.receiveMessage

    val orderCanceled = signalRService.orderedCanceled
    val orderStatusUpdated = signalRService.orderStatusUpdated
    val driverChanged = signalRService.driverChanged
    val orderPaid = signalRService.userOrderPaidConfirmation
    val runningOrdersLiveData = MutableLiveData<Resource<GetRunningOrdersResponse?>>()

    fun getNewRunningOrders() {

        clearMessageChat()

//        newRunningOrdersLiveData.addSource(repo.getNewRunningOrdersLD()) {
//            val data = it.data
//            if (data is GetRunningOrdersResponse) {
//                newRunningOrdersLiveData.postValue(Resource.success(checkOrdersData(data)))
//            } else
//                newRunningOrdersLiveData.postValue(Resource.success(null))
//            newRunningOrdersLiveData.postValue(it)
//        }
    }

    fun getRunningOrders() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getNewRunningOrders()) {
                is APICallResult.Success<*> -> {
                    val data = response.data
                    if (data is GetRunningOrdersResponse) {
                        runningOrdersLiveData.postValue(Resource.success(checkOrdersData(data)))
                    } else
                        runningOrdersLiveData.postValue(Resource.success(null))
                }

                is APICallResult.Error<*> -> {
                    runningOrdersLiveData.postValue(
                        Resource.error(
                            response.toErrorMessage().toString()
                        )
                    )
                }
            }
        }
    }


    fun refreshRunningOrders() {
        getNewRunningOrders()
    }

    fun clearMessageChat() {
        messagesChatMap.clear()
        messageBadgesCount.value = messagesChatMap
    }

    fun onReceiveMessage(messageJson: JsonObject) {
        val message = Parser.getChatMessageFromJson(messageJson)
        message?.orderId?.let { orderId ->
            val list = messagesChatMap[orderId] ?: ArrayList()
            //if messageFound
            list.forEach {
                if (it.messageDate == message.messageDate) {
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

    private fun checkOrdersData(data: GetRunningOrdersResponse): GetRunningOrdersResponse {
        data.response?.map {
            it.orderPaymentInfo =
                OrderPaymentInfo(it.paymentType,it.orderType,it.estimatingOrderPrice,it.deliveryFee,it.isPaid!!,
                   it.finalTotal?.toFloat(), it.cashFromCustomer,it.cashToStore)

            it.orderUserInfo = OrderUserInfo(it.id,it.name,it.phoneNumber,it.profileImageURL)
        }
        return data
    }

}