package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class IssueInvoiceViewModel @Inject constructor(
    val orderProcess: OrderProcess,
    val courierSignalRService: CourierSocket
) : ViewModel() {


    val isDriverChanged = courierSignalRService.driverChanged.asLiveData()
    val isOrderCanceled = courierSignalRService.orderedCanceled.asLiveData()
    val isStoreCanceled = courierSignalRService.storeOrderCanceled.asLiveData()
    val closeOrderBySystem = courierSignalRService.closeOrderBySystem.asLiveData()

    val isPaidConfirmation = courierSignalRService.userOrderPaidConfirmation.asLiveData()

    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }


}