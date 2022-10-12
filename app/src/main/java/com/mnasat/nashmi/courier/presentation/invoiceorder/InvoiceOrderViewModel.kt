package com.mnasat.nashmi.courier.presentation.invoiceorder

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.mnasat.nashmi.courier.data.repositories.repositries.InvoiceOrderRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InvoiceOrderViewModel @Inject constructor(
    val invoiceRepo: InvoiceOrderRepo
) : ViewModel() {

    val getOrderDetails = MutableLiveData<Pair<String, Boolean>>()

    val orderDetails = Transformations.switchMap(getOrderDetails) {
        invoiceRepo.getDetails(it.first, it.second)
    }

}