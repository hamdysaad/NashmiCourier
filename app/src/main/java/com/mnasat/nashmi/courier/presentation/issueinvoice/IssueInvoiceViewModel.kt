package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.responses.DriverOrderResponse
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess

class IssueInvoiceViewModel(val orderProcess: OrderProcess ,val courierSignalRService: CourierSignalRService) : ViewModel() {


     val isDriverChanged = courierSignalRService.driverChanged.asLiveData()
     val isOrderCanceled = courierSignalRService.orderedCanceled.asLiveData()
     val isStoreCanceled = courierSignalRService.storeOrderCanceled.asLiveData()
     val closeOrderBySystem = courierSignalRService.closeOrderBySystem.asLiveData()

     val isPaidConfirmation = courierSignalRService.userOrderPaidConfirmation.asLiveData()

    var orderModelDriverOrderResponse: DriverOrderResponse? = null
    val sendIssueInvoiceReq = MutableLiveData<IssueInvoiceModel>()


    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }



}