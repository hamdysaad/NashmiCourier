package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.usecaes.chat.GetUnreadMessagesUseCase
import com.google.gson.JsonObject
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class RunningOrderViewModel @Inject constructor(
    val courierSignalRService: CourierSocket,
    val repo: MainFragmentRepo,
    private val unreadMessageUsecase: GetUnreadMessagesUseCase,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle
) : ViewModel() {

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

    val refreshUnreadMessagesCountReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION) {
                refreshUnreadMessagesCount()
            }
        }
    }

    fun getRunningOrders(refreshUnreadCount: Boolean = false) {
        clearMessageChat()
        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getNewRunningOrders()) {
                is APICallResult.Success<*> -> {
                    viewModelScope.launch {val data = response.data
                    if (data is GetRunningOrdersResponse) {
                        val currentRunningOrders = checkOrdersData(data.response) as MutableList<RunningOrdersResponse>
                        updateDriverLocationSingle.setOrderId(currentRunningOrders.firstOrNull()?.id)
                        runningOrdersLiveData.setValue(Resource.success(currentRunningOrders))
                        if (refreshUnreadCount && currentRunningOrders.isNotEmpty())
                            getUnreadMessages(currentRunningOrders)
                    } else
                        runningOrdersLiveData.setValue(Resource.success(null))


                        //Handle Selected tab
                        val it = runningOrdersLiveData.value?.data ?: emptyList()
                        if (it.isNullOrEmpty()) {
                            setSelectedPosition(0)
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


    @Synchronized
    private suspend fun getUnreadMessages(ordersList: List<RunningOrdersResponse>) {
        withContext(Dispatchers.IO) {
            val ids = ordersList.filter { !it.id.isNullOrEmpty() }.map { it.id!! }
            unreadMessageUsecase.getListOfOrdersUnreadMessagesCount(ids) { countList ->
                if (countList.isNotEmpty()) {
                    val updatedList = ordersList.map { order ->
                        order.copy(
                            unReadMessageCount = countList.find { it.orderId == order.id }
                                ?.unReadedMessageCount ?: 0
                        )
                    }
                    runningOrdersLiveData.postValue(Resource.success(updatedList))
                }
            }
        }
    }

    fun refreshUnreadMessagesCount() {
        viewModelScope.launch {
            runningOrdersLiveData.value?.data?.let {
                getUnreadMessages(it)
            }
        }
    }


    fun refreshRunningOrders(refreshUnreadCount: Boolean = false) {
        getRunningOrders(refreshUnreadCount)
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