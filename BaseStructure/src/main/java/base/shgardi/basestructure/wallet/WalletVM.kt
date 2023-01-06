package base.shgardi.basestructure.wallet

import androidx.databinding.ObservableField
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class WalletVM @Inject constructor(
    val chargeWalletRepo: WalletRepo
) : ViewModel() {

    /*Start Get Wallet Value*/
    val balanceObservableField = ObservableField<String>("0.0")
    val getWalletValue = MutableLiveData<Boolean>()

    private val walletValueRes = Transformations.switchMap(getWalletValue) {
        chargeWalletRepo.getWalletValue()
    }

    val onWalletValueRes = Transformations.map(walletValueRes) {

        if (it.data != null) {
            val balance = it.data?.response?.balance
            balanceObservableField.set(balance?.toDouble()?.toString())
        }

        if (it.status != Status.SUCCESS)
            it
        else {
            val balance = it.data?.response?.balance
            balanceObservableField.set(balance?.toDouble()?.toString())
            it
        }

    }

    private fun fetchWalletValue() {
        getWalletValue.value = true
    }

    fun refreshWallet() {
        getWalletValue.let {
            it.value = it.value
        }
    }
    /*End Wallet Value*/


    init {

        fetchWalletValue()
    }


    fun updateWalletValue() {
        fetchWalletValue()
    }

}