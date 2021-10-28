package com.mnasat.nashmi.courier.presentation.home.runningorders

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.GetNewRunningOrdersResponse
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.domain.models.responses.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RunningOrderViewModel(signalRService: SignalRService, val repo: MainFragmentRepo) :
    ViewModel() {


    val messagesChatMap = HashMap<String, ArrayList<MessageResponse>>()

    val messageBadgesCount = MutableLiveData<HashMap<String, ArrayList<MessageResponse>>>()

    val newRunningOrdersLiveData = MediatorLiveData<Resource<GetNewRunningOrdersResponse?>>()

    val errorMessage = MutableLiveData<String>()

    val closeOrderBySystemResponse = signalRService.closeOrderBySystem
    val dropOffUpdated = signalRService.orderDropOffUpdated

    val receiveMessage = signalRService.receiveMessage

    val orderCanceled = signalRService.orderedCanceled
    val orderStatusUpdated = signalRService.orderStatusUpdated
    val driverChanged = signalRService.driverChanged
    val orderPaid = signalRService.userOrderPaidConfirmation

    fun getNewRunningOrders() {

        clearMessageChat()

        newRunningOrdersLiveData.addSource(repo.getNewRunningOrdersLD()) {
            val data = it.data
            if (data is GetNewRunningOrdersResponse) {
                newRunningOrdersLiveData.postValue(Resource.success(checkOrdersData(data)))
            } else
                newRunningOrdersLiveData.postValue(Resource.success(null))
            newRunningOrdersLiveData.postValue(it)
        }
    }

    fun getRunningOrdersLd(): LiveData<Resource<GetNewRunningOrdersResponse?>> {

        val newRunningOrdersLiveData = MutableLiveData<Resource<GetNewRunningOrdersResponse?>>()
        viewModelScope.launch(Dispatchers.IO) {
            when (val response = repo.getNewRunningOrders()) {
                is APICallResult.Success<*> -> {

                    val data = response.data
                    if (data is GetNewRunningOrdersResponse) {
                        newRunningOrdersLiveData.postValue(Resource.success(checkOrdersData(data)))
                    } else
                        newRunningOrdersLiveData.postValue(Resource.success(null))
                }

                is APICallResult.Error<*> -> {
                    newRunningOrdersLiveData.postValue(
                        Resource.error(
                            response.toErrorMessage().toString()
                        )
                    )
                }
            }
        }

        return newRunningOrdersLiveData
    }


    fun refreshRunningOrders() {
        getNewRunningOrders()
    }

    fun clearMessageChat() {
        messagesChatMap.clear()
        messageBadgesCount.value = messagesChatMap
    }

    fun onRecieveMessage(messageJson: JsonObject) {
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

    private fun checkOrdersData(data: GetNewRunningOrdersResponse): GetNewRunningOrdersResponse {
        data.response?.map {
            it.orderPaymentInfo =
                OrderPaymentInfo(it.paymentType,it.orderType,1,it.deliveryFee,it.isPaid!!,
                   it.finalTotal?.toFloat(), it.cashFromCustomer,it.cashToStore)
        }
        return data
    }


    fun getCourierPayToStore(runningOrder: NewRunningOrdersResponse): Float? {
        return if (runningOrder.paymentType == PaymentType.Cash)
            runningOrder.finalTotal?.toFloat()
        else
            null
    }

//    fun setupDeliveryFee(orderType: Int ) {
//
//        if (orderType == OrderType.MERCHANT && deliveryFee == 0.0 && distanceTimesR == 0.0) {
//            tvDeliveryFee?.text = context?.getString(R.string.to_be_determined)
//            tvSar?.visibility = View.GONE
//        } else {
//            tvDeliveryFee?.text = ((deliveryFeeR?.toFloat()
//                ?: 0f) + (extraFeeR?.toFloat() ?: 0f) + (extraStoreFeeR?.toFloat()
//                ?: 0f)).toString()
//            //tvDeliveryFee?.textSize = 26f
//            tvSar?.visibility = View.VISIBLE
//        }
//    }


}