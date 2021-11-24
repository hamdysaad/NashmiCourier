package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.responses.DriverOrderResponse
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess

class IssueInvoiceViewModel(val orderProcess: OrderProcess ,val signalRService: SignalRService) : ViewModel() {


     val isDriverChanged = signalRService.driverChanged.asLiveData()
     val isOrderCanceled = signalRService.orderedCanceled.asLiveData()
     val isStoreCanceled = signalRService.storeOrderCanceled.asLiveData()
     val closeOrderBySystem = signalRService.closeOrderBySystem.asLiveData()

     val isPaidConfirmation = signalRService.userOrderPaidConfirmation.asLiveData()

    var orderModelDriverOrderResponse: DriverOrderResponse? = null
    val sendIssueInvoiceReq = MutableLiveData<IssueInvoiceModel>()


    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }



}