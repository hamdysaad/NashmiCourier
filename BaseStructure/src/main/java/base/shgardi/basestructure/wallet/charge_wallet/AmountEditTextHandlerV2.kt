package base.shgardi.basestructure.wallet.charge_wallet

import androidx.core.widget.doOnTextChanged
import base.shgardi.basestructure.databinding.FragmentChargeWalletV2Binding
import base.shgardi.basestructure.wallet.WalletViewModel
import timber.log.Timber

class AmountEditTextHandlerV2(
    val walletActivityAbstract: AbstractChargeWalletActivityv2,
    val binding: FragmentChargeWalletV2Binding?,
    val walletViewModel: WalletViewModel
) {


    val amountRGHandler = walletActivityAbstract.amountRGHandler

    init {

        binding?.amountET?.let {

            it.setOnClickListener { v ->
                Timber.e("setOnClickListener ${it.isFocused}")
                if (it.text.isNullOrEmpty())
                    amountRGHandler?.clearAmountSelection()
            }

            it.doOnTextChanged { text, start, before, count ->
                if (!text?.trim().isNullOrEmpty())
                    walletViewModel.requiredChargedAmount = text.toString().toFloat()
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