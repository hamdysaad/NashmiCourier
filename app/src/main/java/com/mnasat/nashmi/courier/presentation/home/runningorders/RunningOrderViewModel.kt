package com.mnasat.nashmi.courier.presentation.home.runningorders

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.android.synthetic.main.fragment_main.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RunningOrderViewModel(val courierSignalRService: CourierSignalRService, val repo: MainFragmentRepo) : ViewModel() {

    val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()
    val messageBadgesCount = MutableLiveData<HashMap<String, ArrayList<MessageResponse>>>()

    // val newRunningOrdersLiveData = MutableLiveData<Resource<GetRunningOrdersResponse?>>()

    val errorMessage = MutableLiveData<String>()

    val runningOrdersLiveData = MutableLiveData<Resource<List<RunningOrdersResponse>?>>()
    val countRunningOrdersLiveData = MutableLiveData<Int>()
    val startTabPos = MutableLiveData<Int>()


    fun setSelectedPosition(pos: Int) {
        viewModelScope.launch {
            startTabPos.value = pos
        }

    }

    fun getRunningOrders() {
        clearMessageChat()
        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getNewRunningOrders()) {
                is APICallResult.Success<*> -> {
                    viewModelScope.launch {
                        val data = response.data
                        if (data is GetRunningOrdersResponse) {
                            val currentRunningOrders = checkOrdersData(data.response) as MutableList<RunningOrdersResponse>
                            runningOrdersLiveData.setValue(Resource.success(currentRunningOrders))
                        } else
                            runningOrdersLiveData.setValue(Resource.success(null))


                        //Handle Selected tab
                        val it = runningOrdersLiveData.value?.data ?: emptyList()
                        if (it.isNullOrEmpty()) {
                            if (getAppLanguage() == "en-US") {
                                setSelectedPosition(0)
                            } else {
                                setSelectedPosition(2)
                            }
                        } else
                            setSelectedPosition(1)
                    }
                }
                is APICallResult.Error<*> -> {
                    runningOrdersLiveData.postValue(
                            Resource.error(
                                    response.toErrorMessage().toString()
                            )
                    )

                    setSelectedPosition(0)
                }
            }
        }
    }


    fun refreshRunningOrders() {
        getRunningOrders()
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

    private fun checkOrdersData(data: List<RunningOrdersResponse>?): List<RunningOrdersResponse>? {
        data?.map {
            it.orderPaymentInfo =
                    OrderPaymentInfo(
                            it.paymentType,
                            it.orderType,
                            it.estimatingOrderPrice,
                            it.deliveryFee,
                            it.extraFee ?: 0f,
                            it.isPaid!!,
                            it.finalTotal?.toFloat(),
                            it.cashFromCustomer,
                            it.cashToStore
                    )

            it.orderUserInfo = OrderUserInfo(it.id, it.name, it.phoneNumber, it.profileImageURL)
        }
        return data
    }

}