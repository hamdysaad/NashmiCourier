package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.*
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.domain.usecases.orders.GetRunningOrdersUseCase
import com.mnasat.nashmi.courier.presentation.models.OrderModel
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
    private val ordersRepository: OrdersRepository
) : ViewModel() {


    val isDriverChanged = courierSignalRService.driverChanged.asLiveData()
    val isOrderCanceled = courierSignalRService.orderedCanceled.asLiveData()
    val isStoreCanceled = courierSignalRService.storeOrderCanceled.asLiveData()
    val closeOrderBySystem = courierSignalRService.closeOrderBySystem.asLiveData()
    var mLDDriverStateResponse = MutableLiveData<NetworkResource<OrderModel?>>()

    val isPaidConfirmation = courierSignalRService.userOrderPaidConfirmation.asLiveData()

    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<NetworkResource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }

    fun getRunningOrderDetails(orderId: String) {
        viewModelScope.launch(Dispatchers.Default) {
            mLDDriverStateResponse.postValue(NetworkResource.loading())
            mLDDriverStateResponse.postValue(ordersRepository.getOrderDetails(orderId))
        }
    }


}