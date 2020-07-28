package com.mnasat.nashmi.courier.revamp.order.put_price

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.revamp.order.OrderProcess
import com.mnasat.nashmi.courier.service.signalr.SignalRService

class IssueInvoiceViewModel(val orderProcess: OrderProcess) : ViewModel() {


    var orderModelResponse: Response? = null
    val sendIssueInvoiceReq = MutableLiveData<IssueInvoiceModel>()

    val sendIssueInvoiceConfirm = Transformations.switchMap(sendIssueInvoiceReq){
        orderProcess.sendIssueInvoice(it)
    }


    fun sendIssueInvoice( issueInvoiceModel: IssueInvoiceModel) {

        sendIssueInvoiceReq.value = issueInvoiceModel
    }

    fun resendIssueInvoice() {
        sendIssueInvoiceReq.value?.let {

            sendIssueInvoiceReq.value = it
        }
    }

}