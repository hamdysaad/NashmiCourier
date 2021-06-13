package com.mnasat.nashmi.courier.presentation.issueinvoice

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.DriverOrderResponse
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.revamp.order.AbstractOrderStep
import com.mnasat.nashmi.courier.revamp.order.OrderProcess

class IssueInvoiceViewModel(val orderProcess: OrderProcess) : ViewModel() {


    var orderModelDriverOrderResponse: DriverOrderResponse? = null
    val sendIssueInvoiceReq = MutableLiveData<IssueInvoiceModel>()



    fun sendIssueInvoice( issueInvoiceModel: IssueInvoiceModel): MediatorLiveData<Resource<AbstractOrderStep?>> {
        return  orderProcess.sendIssueInvoice(issueInvoiceModel)
    }

    fun resendIssueInvoice() {
        sendIssueInvoiceReq.value?.let {

            sendIssueInvoiceReq.value = it
        }
    }

}