package com.mnasat.nashmi.courier.ui.fragment.wallet

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.asLiveData
import com.mnasat.nashmi.courier.presentation.models.CommissionModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class ComisionViewModel : ViewModel() {

    val transactionAmount = MutableLiveData<Double>(0.0)
    val walletValue = MutableLiveData<Double>(0.0)
    val commisionValue = MutableLiveData<Double>(0.0)
    val commisionVatValue = MutableLiveData<Double>(0.0)

    val commisionFlow = combine(
            walletValue.asFlow(),
            transactionAmount.asFlow(),
            commisionValue.asFlow(),
            commisionVatValue.asFlow()
    ) { wallet, transaction, comission, comissionVat ->
        CommisionModel(walletValue = wallet, transactionValue = transaction, commision = comission, commissionVat = comissionVat)
    }.flatMapLatest { comisionModel ->
        flow {
            emit(comisionModel)
        }
    }.asLiveData()


}