package com.mnasat.nashmi.courier.presentation.home.runningorders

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
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSound
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.shgardi.network.NetworkResource
import com.shgardi.socket.SocketMethodObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import shgardi.order.chat.group.domain.UnreadMessagesObserver
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class RunningOrderViewModel @Inject constructor(
    val repo: HitMapRepository,
    private val runningOrders: RunningOrders,
    private val forceDriverAcceptedOrderSocketListener: ForceDriverAcceptedOrderSocketListener,
    private val unreadMessagesObserver: UnreadMessagesObserver

) : ViewModel() {

    private val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()
    private val messageBadgesCount = MutableLiveData<HashMap<String, ArrayList<MessageResponse>>>()
    val errorMessage = MutableLiveData<String>()
    val runningOrdersLiveData = MutableLiveData<NetworkResource<List<RunningOrdersResponse>?>>()
    private val observe: SocketMethodObserver<String?> = SocketMethodObserver {
        runningOrders.refresh()
        AssigningSound.play(it)
    }
    init {
        initRunningOrders()
        listenOnForceAccept()
        reloadMessageCount()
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
                            runningOrdersLiveData.value = NetworkResource.success(
                                currentRunningOrders
                            )
                            currentRunningOrders
                        }
                    )
                }
                reloadMessageCount()
            }
        }
    }

    fun getRunningOrders(refreshUnreadCount: Boolean = false) {
        viewModelScope.launch {
            val runningOrdersResource = runningOrders.refreshAwait()
            val runninglist = runningOrdersResource.data ?: emptyList()
            if (refreshUnreadCount && runninglist.isNotEmpty())
                reloadMessageCount()
        }
    }

    private fun reloadMessageCount() {
        viewModelScope.launch {
            val runningOrdersResource = runningOrders.refreshAwait()
            val runninglist = runningOrdersResource.data ?: emptyList()
            CoroutineScope(Dispatchers.IO).launch {
                val ids = runninglist.filter { !it.id.isNullOrEmpty() }.map { it.id!! }
                unreadMessagesObserver.reloadUnreadMessages(ids)
                getUnreadMessages(runninglist)
            }
        }
    }
    private suspend fun getUnreadMessages(ordersList: List<RunningOrdersResponse>) {
        withContext(Dispatchers.IO) {
            unreadMessagesObserver.unreadMessagesFlow.collect() { countList ->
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
                    cashFromCustomer = it.cashFromCustomer,
                    cashToStore = it.cashToStore,
                    orderStatus = it.orderStatus,
                    deliveryType = it.deliveryType,
                )

            it.orderUserInfo = OrderUserInfo(
                it.id,
                it.name,
                it.phoneNumber,
                it.profileImageURL,
                isPhoneNumberDimmed = OrderModel.isPhoneNumberDimmed(it.orderType,it.orderStatus)
            )
        }
        return data ?: emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        forceDriverAcceptedOrderSocketListener.unsubscribe(observe)
    }


}