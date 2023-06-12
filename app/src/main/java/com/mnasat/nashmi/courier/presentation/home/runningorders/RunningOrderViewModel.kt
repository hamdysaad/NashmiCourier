package com.mnasat.nashmi.courier.presentation.home.runningorders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.domain.models.responses.OrderUserInfo
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.ForceDriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.push_notification.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import com.shgardi.socket.SocketMethodObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import shgardi.order.chat.group.domain.GetUnreadMessagesUseCase
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class RunningOrderViewModel @Inject constructor(
    val repo: HitMapRepository,
    private val unreadMessageUsecase: GetUnreadMessagesUseCase,
    private val runningOrders: RunningOrders,
    private val forceDriverAcceptedOrderSocketListener: ForceDriverAcceptedOrderSocketListener
) : ViewModel() {

    private val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()
    private val messageBadgesCount = MutableLiveData<HashMap<String, ArrayList<MessageResponse>>>()
    val errorMessage = MutableLiveData<String>()
    val runningOrdersLiveData = MutableLiveData<NetworkResource<List<RunningOrdersResponse>?>>()
    private val observe: SocketMethodObserver<String?> = SocketMethodObserver {
        runningOrders.refresh()
    }

    val refreshUnreadMessagesCountReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == MyCustomNotificationHandler.REFRESH_UNREAD_MESSAGES_COUNT_ACTION) {
                refreshUnreadMessagesCount()
            }
        }
    }

    init {
        initRunningOrders()
        listenOnForceAccept()
    }



    private fun listenOnForceAccept() {
        forceDriverAcceptedOrderSocketListener.subscribe(observe)
    }


    private fun initRunningOrders() {
        viewModelScope.launch {
            runningOrders.getRunningOrders()
            viewModelScope.launch {
                runningOrders.currentOrdersState.collectLatest {
                    runningOrdersLiveData.postValue(
                        it.map {
                            val currentRunningOrders = checkOrdersData(it)
                            runningOrdersLiveData.setValue(
                                NetworkResource.success(
                                    currentRunningOrders
                                )
                            )
                            currentRunningOrders
                        }
                    )
                }
            }
        }
    }

    fun getRunningOrders(refreshUnreadCount: Boolean = false) {
        clearMessageChat()
        viewModelScope.launch {
            val runningOrdersResource = runningOrders.refreshAwait()
            val runninglist = runningOrdersResource.data ?: emptyList()
            if (refreshUnreadCount && runninglist.isNotEmpty())
                getUnreadMessages(runninglist)
//            if (runninglist.isEmpty()) {
//                setSelectedPosition(0)
//            } else
//                setSelectedPosition(1)
        }
    }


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
                    runningOrdersLiveData.postValue(NetworkResource.success(updatedList))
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

    private fun checkOrdersData(data: List<RunningOrdersResponse>?): List<RunningOrdersResponse> {
        data?.map {
            it.orderPaymentInfo =
                OrderPaymentInfo(
                    paymentMethod = it.paymentType,
                    orderType = it.orderType,
                    estimatingOrderPrice = it.estimatingOrderPrice,
                    deliverFee = it.deliveryFee,
                    userTips = it.extraFee ?: 0f,
                    isPaid = it.isPaid!!,
                    orderTotal = it.finalTotal?.toFloat(),
                    cashFromCustomer = it.cashFromCustomer,
                    cashToStore = it.cashToStore,
                    orderStatus = it.orderStatus,
                    deliveryType = it.deliveryType,
                )

            it.orderUserInfo = OrderUserInfo(it.id, it.name, it.phoneNumber, it.profileImageURL)
        }
        return data ?: emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        forceDriverAcceptedOrderSocketListener.unsubscribe(observe)
    }


}