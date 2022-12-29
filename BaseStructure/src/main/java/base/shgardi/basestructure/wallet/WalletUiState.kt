package base.shgardi.basestructure.wallet

import androidx.databinding.ObservableField

class WalletUiState {

    var walletAmount = ObservableField<String>()
    var minChargeAmount: Float? = null
    var maxChargeAmount: Float? = null
}