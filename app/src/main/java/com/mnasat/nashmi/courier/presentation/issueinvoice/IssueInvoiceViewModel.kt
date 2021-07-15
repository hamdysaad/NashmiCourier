package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.responses.DriverOrderResponse
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.AbstractOrderStep
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess

class IssueInvoiceViewModel(val orderProcess: OrderProcess) : ViewModel() {


    var orderModelDriverOrderResponse: DriverOrderResponse? = null
    val sendIssueInvoiceReq = MutableLiveData<IssueInvoiceModel>()


    fun sendIssueInvoice(issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        return orderProcess.sendIssueInvoice(issueInvoiceModel)
    }



}