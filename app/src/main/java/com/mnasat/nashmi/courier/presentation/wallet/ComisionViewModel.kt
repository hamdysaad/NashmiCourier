package com.mnasat.nashmi.courier.presentation.wallet

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.asLiveData
import com.mnasat.nashmi.courier.presentation.models.CommisionModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

class ComisionViewModel : ViewModel() {

    val transactionAmount = MutableLiveData<Double>(0.0)
    val walletValue = MutableLiveData<Double>(0.0)
    val commisionValue = MutableLiveData<Double>(0.0)
    val minAmount = MutableLiveData<Double>(0.0)
    val maxAmount = MutableLiveData<Double>(0.0)

    val commisionFlow = combine(
        walletValue.asFlow(),
        transactionAmount.asFlow(),
        commisionValue.asFlow(),
        minAmount.asFlow(),
        maxAmount.asFlow(),
    ) { wallet, transaction, comission, min, max ->
        CommisionModel(
            walletValue = wallet,
            transactionValue = transaction,
            commision = comission,
            minTransaction = min,
            maxTransaction = max
        )
    }.flatMapLatest { comisionModel ->
        flow {
            emit(comisionModel)
        }
    }.asLiveData()


}