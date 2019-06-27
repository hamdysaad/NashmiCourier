package com.mnasat.nashmi.courier.ui.fragment.put_price

import android.annotation.SuppressLint
import android.arch.lifecycle.ViewModel
import android.util.Log
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.service.SocketService

class IssueInvoiceViewModel : ViewModel() {
    val TAG = IssueInvoiceViewModel::class.java.simpleName

    @SuppressLint("StaticFieldLeak")
    val mSocketService = SocketService.instance

    fun sendIssueInvoice(event: String, issueInvoiceModel: IssueInvoiceModel) {
            mSocketService?.sendMessage(event, issueInvoiceModel)
            Log.d(TAG, "" + event)
    }

}