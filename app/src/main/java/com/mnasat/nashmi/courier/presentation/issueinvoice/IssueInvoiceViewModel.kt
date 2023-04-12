package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.*
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.domain.usecases.orders.GetRunningOrdersUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderPaidSocketListener
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.order_cancellation.OrderCancellationSubscription
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IssueInvoiceViewModel @Inject constructor(
    val orderProcess: OrderProcess,
    val courierSignalRService: CourierSocket,
    private val ordersRepository: OrdersRepository,
    private val orderCancellationSubscription: OrderCancellationSubscription,
    private val orderPaidSocketListener: OrderPaidSocketListener
) : ViewModel() {


    var mLDDriverStateResponse = MutableLiveData<NetworkResource<OrderModel?>>()

    val isPaidConfirmation = MutableLiveData<String?>()

    val orderCancellationState = orderCancellationSubscription.orderCancellationStatus

    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<NetworkResource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }

    fun getRunningOrderDetails(orderId: String) {
        orderCancellationSubscription.init(orderId)
        initOrderPaidListener(orderId)
        viewModelScope.launch(Dispatchers.Default) {
            mLDDriverStateResponse.postValue(NetworkResource.loading())
            mLDDriverStateResponse.postValue(ordersRepository.getOrderDetails(orderId))
        }
    }

    private fun initOrderPaidListener(orderId: String) {
        isPaidConfirmation.postValue(null)
        orderPaidSocketListener.subscribe{
            if(orderId == it)
                isPaidConfirmation.postValue(it)
        }
    }


}