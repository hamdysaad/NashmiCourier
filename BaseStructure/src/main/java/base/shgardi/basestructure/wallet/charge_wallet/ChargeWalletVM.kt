package base.shgardi.basestructure.wallet.charge_wallet

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class ChargeWalletVM @Inject constructor() : ViewModel() {


    var amountTextField: String? = null
        set(value) {
            field = value
            amount = field
        }

    var amount: String? = null

    fun onAmountSelected(value: String?) {
        amountTextField = null
        amount = value
    }


}