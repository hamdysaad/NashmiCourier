package com.mnasat.nashmi.courier.newInvoice

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel

class NewInvoiceViewModel(val invoiceRepo: NewInvoiceRepo) : ViewModel() {

    val getOrderDetails = MutableLiveData<Pair<String, Boolean>>()

    val orderDetails = Transformations.switchMap(getOrderDetails) {
        invoiceRepo.getOrderDetails(it.first, it.second)
    }

}