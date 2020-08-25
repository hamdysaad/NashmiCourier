package com.mnasat.nashmi.courier.ui.activity

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PersistantViewModel : ViewModel(){

    val walletValueLiveData = MutableLiveData<Double>()
    fun updateWalletValue(walletValue : Double){
        walletValueLiveData.postValue(walletValue)
    }

}