package base.shgardi.basestructure.wallet.charge_wallet

import androidx.core.widget.doOnTextChanged
import base.shgardi.basestructure.databinding.FragmentChargeWalletBinding
import timber.log.Timber

class AmountEditTextHandler(
    val walletActivityAbstract: AbstractChargeWalletActivity,
    val binding: FragmentChargeWalletBinding?,
    val vm: ChargeWalletVM
) {


    val amountRGHandler = walletActivityAbstract.amountRGHandler

    init {

        binding?.amountET?.let {

            it.setOnClickListener { v ->
                Timber.e("setOnClickListener ${it.isFocused}")
                if (it.text.isNullOrEmpty())
                    amountRGHandler?.clearAmountSelection()
            }


            it.setOnFocusChangeListener { v, hasFocus ->
                Timber.e("hasFocus $hasFocus")
                if (hasFocus) {
                    amountRGHandler?.clearAmountSelection()
                }
            }
        }

    }


    fun clearFocus() {
//        binding.amountET.isFocusable = false
//        binding.amountET.clearFocus()
        binding?.amountET?.text = null
    }

}